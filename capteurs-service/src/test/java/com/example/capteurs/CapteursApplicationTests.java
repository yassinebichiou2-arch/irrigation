package com.example.capteurs;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.capteurs.dto.CapteurRequest;
import com.example.capteurs.entity.EtatCapteur;
import com.example.capteurs.entity.TypeCapteur;
import com.example.capteurs.messaging.MesureEnregistreeEvent;
import com.example.capteurs.messaging.RabbitConfig;
import com.example.capteurs.service.CapteurService;

@SpringBootTest
@AutoConfigureMockMvc
class CapteursApplicationTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private CapteurService capteurService;

	/** Remplace RabbitMQ pendant les tests. */
	@MockitoBean
	private RabbitTemplate rabbitTemplate;

	private String mesuresDe(EtatCapteur etat) {
		Long id = capteurService.creer(new CapteurRequest(TypeCapteur.HUMIDITE, "Parcelle Nord", etat,
				LocalDate.of(2026, 1, 15))).getId();
		return "/api/capteurs/" + id + "/mesures";
	}

	private void envoyer(String url, String json, int statutAttendu) throws Exception {
		mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().is(statutAttendu));
	}

	@Test
	void derniereMesureEstLaPlusRecente() throws Exception {
		String url = mesuresDe(EtatCapteur.ACTIF);
		envoyer(url, "{\"valeur\": 42.5}", 201);
		envoyer(url, "{\"valeur\": 28}", 201);

		mvc.perform(get(url + "/derniere")).andExpect(status().isOk())
				.andExpect(jsonPath("$.valeur").value(28.0))
				.andExpect(jsonPath("$.unite").value("%"));
		mvc.perform(get(url)).andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void mesurePublieeSurRabbitMQ() throws Exception {
		envoyer(mesuresDe(EtatCapteur.ACTIF), "{\"valeur\": 42.5}", 201);

		verify(rabbitTemplate).convertAndSend(eq(RabbitConfig.EXCHANGE), eq(RabbitConfig.ROUTING_KEY),
				any(MesureEnregistreeEvent.class));
	}

	@Test
	void mesureEnregistreeMemeSiRabbitMQEstArrete() throws Exception {
		doThrow(new AmqpConnectException(new java.net.ConnectException("test"))).when(rabbitTemplate)
				.convertAndSend(any(String.class), any(String.class), any(Object.class));

		envoyer(mesuresDe(EtatCapteur.ACTIF), "{\"valeur\": 42.5}", 201);
	}

	@Test
	void mesureRefuseeSiCapteurEnPanne() throws Exception {
		envoyer(mesuresDe(EtatCapteur.EN_PANNE), "{\"valeur\": 30}", 409);
	}

	@Test
	void mesureRefuseeSiHumiditeImpossible() throws Exception {
		envoyer(mesuresDe(EtatCapteur.ACTIF), "{\"valeur\": 130}", 409);
	}

	@Test
	void capteurInvalideRefuse() throws Exception {
		envoyer("/api/capteurs", "{\"localisation\": \"\"}", 400);
	}

	@Test
	void suppressionDuCapteurEtDeSesMesures() throws Exception {
		String url = mesuresDe(EtatCapteur.ACTIF);
		envoyer(url, "{\"valeur\": 42.5}", 201);
		String capteur = url.replace("/mesures", "");

		mvc.perform(delete(capteur)).andExpect(status().isNoContent());
		mvc.perform(get(capteur)).andExpect(status().isNotFound());
	}

}
