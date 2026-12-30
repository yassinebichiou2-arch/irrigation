package com.example.irrigation.service;

import org.springframework.stereotype.Service;

import com.example.irrigation.dto.EvaluationResponse;
import com.example.irrigation.dto.MesureLue;
import com.example.irrigation.dto.ResultatEvaluation;
import com.example.irrigation.dto.SourceMesure;
import com.example.irrigation.entity.Parcelle;
import com.example.irrigation.exception.RegleMetierException;

import lombok.RequiredArgsConstructor;

/** Lit la derniere mesure (ou celle de secours), puis applique la decision. */
@Service
@RequiredArgsConstructor
public class EvaluationService {

	private final ParcelleService parcelleService;
	private final DecisionService decisionService;
	private final LectureCapteurService lectureCapteurService;
	private final DerniereMesureService derniereMesureService;

	public MesureLue derniereMesure(Long parcelleId) {
		Parcelle parcelle = parcelleService.trouver(parcelleId);
		MesureLue mesure = lectureCapteurService.lire(parcelle.getCapteurId());
		if (mesure.source() == SourceMesure.CAPTEURS) {
			derniereMesureService.memoriser(mesure.capteurId(), mesure.valeur(), mesure.unite(), mesure.dateMesure());
		}
		return mesure;
	}

	public ResultatEvaluation evaluer(Long parcelleId) {
		MesureLue mesure = derniereMesure(parcelleId);
		if (!"%".equals(mesure.unite())) {
			throw new RegleMetierException("Le capteur " + mesure.capteurId() + " ne mesure pas l'humidite");
		}
		EvaluationResponse resultat = decisionService.decider(parcelleId, mesure.valeur());
		return new ResultatEvaluation(parcelleId, mesure, resultat.decision(), resultat.action());
	}

}
