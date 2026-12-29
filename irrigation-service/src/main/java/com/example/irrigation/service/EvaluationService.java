package com.example.irrigation.service;

import org.springframework.stereotype.Service;

import com.example.irrigation.client.CapteursClient;
import com.example.irrigation.client.MesureDto;
import com.example.irrigation.dto.EvaluationResponse;
import com.example.irrigation.entity.Parcelle;
import com.example.irrigation.exception.RegleMetierException;

import lombok.RequiredArgsConstructor;

/** Demande la derniere mesure a Capteurs (OpenFeign), puis applique la decision. */
@Service
@RequiredArgsConstructor
public class EvaluationService {

	private final ParcelleService parcelleService;
	private final DecisionService decisionService;
	private final CapteursClient capteursClient;

	public MesureDto derniereMesure(Long parcelleId) {
		Parcelle parcelle = parcelleService.trouver(parcelleId);
		// Etape 4 : timeout, retry, circuit breaker et derniere mesure connue ici
		return capteursClient.derniereMesure(parcelle.getCapteurId());
	}

	public EvaluationResponse evaluer(Long parcelleId) {
		MesureDto mesure = derniereMesure(parcelleId);
		if (!"%".equals(mesure.unite())) {
			throw new RegleMetierException("Le capteur " + mesure.capteurId() + " ne mesure pas l'humidite");
		}
		return decisionService.decider(parcelleId, mesure.valeur());
	}

}
