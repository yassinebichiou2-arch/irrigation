package com.example.irrigation.service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.irrigation.dto.MesureLue;
import com.example.irrigation.dto.SourceMesure;
import com.example.irrigation.entity.DerniereMesure;
import com.example.irrigation.exception.MesureIndisponibleException;
import com.example.irrigation.repository.DerniereMesureRepository;

@Service
public class DerniereMesureService {

	private final DerniereMesureRepository repository;
	private final Duration validite;

	public DerniereMesureService(DerniereMesureRepository repository,
			@Value("${irrigation.validite-mesure}") Duration validite) {
		this.repository = repository;
		this.validite = validite;
	}

	/** Memorise la mesure. Renvoie false si une mesure plus recente est deja connue. */
	@Transactional
	public boolean memoriser(Long capteurId, Double valeur, String unite, Instant dateMesure) {
		Instant date = dateMesure.truncatedTo(ChronoUnit.MILLIS);
		boolean depassee = repository.findById(capteurId)
				.filter(connue -> date.isBefore(connue.getDateMesure()))
				.isPresent();
		if (depassee) {
			return false;
		}
		repository.save(new DerniereMesure(capteurId, valeur, unite, date));
		return true;
	}

	/** Une mesure trop ancienne est refusee : mieux vaut ne rien decider. */
	public MesureLue lireSiValide(Long capteurId) {
		DerniereMesure connue = repository.findById(capteurId).orElseThrow(() -> new MesureIndisponibleException(
				"Service Capteurs indisponible et aucune mesure connue pour le capteur " + capteurId));
		if (connue.getDateMesure().plus(validite).isBefore(Instant.now())) {
			throw new MesureIndisponibleException("Service Capteurs indisponible et derniere mesure trop ancienne ("
					+ connue.getDateMesure() + ")");
		}
		return new MesureLue(capteurId, connue.getValeur(), connue.getUnite(), connue.getDateMesure(),
				SourceMesure.DERNIERE_CONNUE);
	}

}
