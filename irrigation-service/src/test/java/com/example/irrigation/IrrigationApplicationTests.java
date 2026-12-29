package com.example.irrigation;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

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
import com.example.irrigation.service.ParcelleService;

@SpringBootTest
@AutoConfigureMockMvc
class IrrigationApplicationTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ParcelleService parcelleService;

	@Autowired
	private MesureConsumer mesureConsumer;

	/** Remplace le vrai service Capteurs pendant les tests. */
	@MockitoBean
	private CapteursClient capteursClient;

	private String creerParcelle() {
		Long id = parcelleService.creer(new ParcelleRequest("Parcelle Nord", 100.0, 30.0, 60.0, 1L)).getId();
		return "/api/parcelles/" + id;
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
