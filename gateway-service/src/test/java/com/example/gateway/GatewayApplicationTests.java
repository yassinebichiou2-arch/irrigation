package com.example.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.sun.net.httpserver.HttpServer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class GatewayApplicationTests {

	/** Faux services : repondent leur nom, le chemin et l'identifiant recu. */
	private static final HttpServer CAPTEURS = fauxService("capteurs");
	private static final HttpServer IRRIGATION = fauxService("irrigation");

	@Value("${local.server.port}")
	private int port;

	private static HttpServer fauxService(String nom) {
		try {
			HttpServer serveur = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
			serveur.createContext("/", echange -> {
				byte[] corps = (nom + " " + echange.getRequestURI().getPath() + " "
						+ echange.getRequestHeaders().getFirst("X-Correlation-Id")).getBytes(StandardCharsets.UTF_8);
				echange.sendResponseHeaders(200, corps.length);
				echange.getResponseBody().write(corps);
				echange.close();
			});
			serveur.start();
			return serveur;
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	@DynamicPropertySource
	static void adressesDesFauxServices(DynamicPropertyRegistry registre) {
		registre.add("test.capteurs.url", () -> "http://localhost:" + CAPTEURS.getAddress().getPort());
		registre.add("test.irrigation.url", () -> "http://localhost:" + IRRIGATION.getAddress().getPort());
	}

	@AfterAll
	static void arreter() {
		CAPTEURS.stop(0);
		IRRIGATION.stop(0);
	}

	private HttpResponse<String> appeler(String methode, String chemin, String... enTetes) throws Exception {
		HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin))
				.method(methode, HttpRequest.BodyPublishers.noBody());
		if (enTetes.length > 0) {
			requete.headers(enTetes);
		}
		return HttpClient.newHttpClient().send(requete.build(), HttpResponse.BodyHandlers.ofString());
	}

	@Test
	void chaqueCheminVaVersLeBonService() throws Exception {
		assertTrue(appeler("GET", "/api/capteurs/1/mesures").body().startsWith("capteurs /api/capteurs/1/mesures"));
		assertTrue(appeler("GET", "/api/parcelles").body().startsWith("irrigation /api/parcelles"));
		assertTrue(appeler("GET", "/api/resilience").body().startsWith("irrigation /api/resilience"));
	}

	@Test
	void identifiantTransmisAuServiceEtRenvoyeAuClient() throws Exception {
		HttpResponse<String> reponse = appeler("GET", "/api/capteurs", "X-Correlation-Id", "test-123");

		assertEquals("test-123", reponse.headers().firstValue("X-Correlation-Id").orElseThrow());
		assertTrue(reponse.body().endsWith("test-123"));
	}

	@Test
	void identifiantCreeSiAbsent() throws Exception {
		assertTrue(appeler("GET", "/api/capteurs").headers().firstValue("X-Correlation-Id").isPresent());
	}

	@Test
	void cheminInconnuRefuse() throws Exception {
		assertEquals(404, appeler("GET", "/inconnu").statusCode());
	}

	@Test
	void corsAutoriseSeulementAngular() throws Exception {
		HttpResponse<String> angular = appeler("OPTIONS", "/api/capteurs", "Origin", "http://localhost:4200",
				"Access-Control-Request-Method", "POST");
		HttpResponse<String> autre = appeler("OPTIONS", "/api/capteurs", "Origin", "http://autre-site.test",
				"Access-Control-Request-Method", "POST");

		assertEquals("http://localhost:4200",
				angular.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
		assertEquals(403, autre.statusCode());
	}

}
