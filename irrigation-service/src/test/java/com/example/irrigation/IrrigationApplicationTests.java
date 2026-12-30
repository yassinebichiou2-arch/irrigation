package com.example.irrigation;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.irrigation.client.CapteursClient;
import com.example.irrigation.client.MesureDto;
import com.example.irrigation.dto.ParcelleRequest;
import com.example.irrigation.messaging.MesureConsumer;
import com.example.irrigation.messaging.MesureEnregistreeEvent;
import com.example.irrigation.service.DerniereMesureService;
import com.example.irrigation.service.ParcelleService;

import feign.FeignException;
import feign.Request;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@SpringBootTest
@AutoConfigureMockMvc
class IrrigationApplicationTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ParcelleService parcelleService;

	@Autowired
	private MesureConsumer mesureConsumer;

	@Autowired
	private DerniereMesureService derniereMesureService;

	@Autowired
	private CircuitBreakerRegistry circuitBreakerRegistry;

	/** Remplace le vrai service Capteurs pendant les tests. */
	@MockitoBean
	private CapteursClient capteursClient;

	@BeforeEach
	void refermerLeCircuit() {
		circuitBreakerRegistry.circuitBreaker("capteurs").reset();
	}

	private String creerParcelle() {
		return creerParcelle(1L);
	}

	private String creerParcelle(Long capteurId) {
		Long id = parcelleService.creer(new ParcelleRequest("Parcelle Nord", 100.0, 30.0, 60.0, capteurId)).getId();
		return "/api/parcelles/" + id;
	}

	private void capteursEnPanne(Long capteurId) {
		when(capteursClient.derniereMesure(capteurId)).thenThrow(new IllegalStateException("panne simulee"));
	}

	private void evaluer(String parcelle, double valeur, String unite, int statutAttendu, String decision)
			throws Exception {
		when(capteursClient.derniereMesure(1L)).thenReturn(new MesureDto(1L, 1L, valeur, unite, Instant.now()));
		var resultat = mvc.perform(post(parcelle + "/evaluer")).andExpect(status().is(statutAttendu));
		if (decision != null) {
			resultat.andExpect(jsonPath("$.decision").value(decision));
		}
	}

	@Test
	void hysteresisEviteLesDeclenchementsRepetes() throws Exception {
		String parcelle = creerParcelle();
		evaluer(parcelle, 45, "%", 200, "AUCUN_CHANGEMENT"); // entre les seuils, rien en cours
		evaluer(parcelle, 25, "%", 200, "DEMARRAGE"); // sous le min
		evaluer(parcelle, 28, "%", 200, "AUCUN_CHANGEMENT"); // deja en cours : pas de doublon
		evaluer(parcelle, 45, "%", 200, "AUCUN_CHANGEMENT"); // entre les seuils : on continue
		evaluer(parcelle, 60, "%", 200, "ARRET"); // max atteint
		evaluer(parcelle, 45, "%", 200, "AUCUN_CHANGEMENT"); // entre les seuils : on ne redemarre pas

		mvc.perform(get(parcelle + "/actions"))
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].statut").value("TERMINEE"))
				.andExpect(jsonPath("$[0].volumeEau").isNumber());
	}

	private MesureEnregistreeEvent evenement(String eventId, int version, Long capteurId, double valeur) {
		return new MesureEnregistreeEvent(eventId, version, 1L, capteurId, valeur, "%", Instant.now());
	}

	@Test
	void messageRecuDeuxFoisTraiteUneSeuleFois() throws Exception {
		Long id = parcelleService.creer(new ParcelleRequest("Parcelle Est", 100.0, 30.0, 60.0, 77L)).getId();

		mesureConsumer.recevoir(evenement("evt-1", 1, 77L, 25)); // demarrage
		mesureConsumer.recevoir(evenement("evt-2", 1, 77L, 65)); // arret
		mesureConsumer.recevoir(evenement("evt-1", 1, 77L, 25)); // doublon : ignore

		mvc.perform(get("/api/parcelles/" + id + "/actions"))
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].statut").value("TERMINEE"));
	}

	@Test
	void panneDeCapteursUtiliseLaDerniereMesureEtOuvreLeCircuit() throws Exception {
		String parcelle = creerParcelle(50L);
		mesureConsumer.recevoir(evenement("evt-50", 1, 50L, 25)); // mesure memorisee, arrosage demarre
		capteursEnPanne(50L);

		mvc.perform(post(parcelle + "/evaluer")).andExpect(status().isOk())
				.andExpect(jsonPath("$.mesure.source").value("DERNIERE_CONNUE"))
				.andExpect(jsonPath("$.mesure.valeur").value(25.0));
		mvc.perform(get("/api/resilience")).andExpect(jsonPath("$.etat").value("OPEN"));

		clearInvocations(capteursClient);
		mvc.perform(post(parcelle + "/evaluer")).andExpect(status().isOk());
		verify(capteursClient, never()).derniereMesure(50L); // circuit ouvert : plus aucun appel
	}

	@Test
	void panneSansMesureConnueDonne503() throws Exception {
		capteursEnPanne(51L);
		mvc.perform(post(creerParcelle(51L) + "/evaluer")).andExpect(status().isServiceUnavailable());
	}

	@Test
	void mesureTropAncienneRefusee() throws Exception {
		derniereMesureService.memoriser(52L, 25.0, "%", Instant.now().minus(Duration.ofHours(1)));
		capteursEnPanne(52L);
		mvc.perform(post(creerParcelle(52L) + "/evaluer")).andExpect(status().isServiceUnavailable());
	}

	@Test
	void capteurSansMesureResteUne404() throws Exception {
		Request requete = Request.create(Request.HttpMethod.GET, "/", Map.of(), null, StandardCharsets.UTF_8, null);
		when(capteursClient.derniereMesure(53L))
				.thenThrow(new FeignException.NotFound("introuvable", requete, null, null));

		mvc.perform(post(creerParcelle(53L) + "/evaluer")).andExpect(status().isNotFound());
		mvc.perform(get("/api/resilience")).andExpect(jsonPath("$.etat").value("CLOSED"));
	}

	@Test
	void versionInconnueRejetee() {
		assertThrows(IllegalArgumentException.class, () -> mesureConsumer.recevoir(evenement("evt-3", 99, 77L, 25)));
	}

	@Test
	void capteurDeTemperatureRefuse() throws Exception {
		evaluer(creerParcelle(), 25, "°C", 409, null);
	}

	@Test
	void seuilsIncoherentsRefuses() throws Exception {
		mvc.perform(post("/api/parcelles").contentType(MediaType.APPLICATION_JSON).content("""
				{"nom": "Sud", "superficie": 50, "seuilHumiditeMin": 70, "seuilHumiditeMax": 40, "capteurId": 1}
				""")).andExpect(status().isBadRequest());
	}

	@Test
	void parcelleInconnue() throws Exception {
		mvc.perform(post("/api/parcelles/9999/evaluer")).andExpect(status().isNotFound());
	}

}
