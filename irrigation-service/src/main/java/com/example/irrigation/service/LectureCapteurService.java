package com.example.irrigation.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.irrigation.client.CapteursClient;
import com.example.irrigation.client.MesureDto;
import com.example.irrigation.dto.MesureLue;
import com.example.irrigation.dto.SourceMesure;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

/**
 * Appel OpenFeign protege par Resilience4j :
 * timeout (OpenFeign) -> circuit breaker -> retry -> fallback sur la derniere mesure connue.
 */
@Service
@RequiredArgsConstructor
public class LectureCapteurService {

	private static final Logger log = LoggerFactory.getLogger(LectureCapteurService.class);

	private final CapteursClient capteursClient;
	private final DerniereMesureService derniereMesureService;

	@Retry(name = "capteurs", fallbackMethod = "mesureDeSecours")
	@CircuitBreaker(name = "capteurs")
	public MesureLue lire(Long capteurId) {
		log.info("Appel du service Capteurs pour le capteur {}", capteurId);
		MesureDto mesure = capteursClient.derniereMesure(capteurId);
		return new MesureLue(mesure.capteurId(), mesure.valeur(), mesure.unite(), mesure.dateMesure(),
				SourceMesure.CAPTEURS);
	}

	/** Capteurs a repondu "404" : ce n'est pas une panne, on transmet l'erreur. */
	public MesureLue mesureDeSecours(Long capteurId, FeignException.NotFound e) {
		throw e;
	}

	/** Panne, timeout ou circuit ouvert. */
	public MesureLue mesureDeSecours(Long capteurId, Throwable e) {
		log.warn("Capteurs indisponible ({}) : derniere mesure connue", e.getClass().getSimpleName());
		return derniereMesureService.lireSiValide(capteurId);
	}

}
