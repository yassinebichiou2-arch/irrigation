package com.example.irrigation.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.irrigation.dto.Decision;
import com.example.irrigation.dto.EvaluationResponse;
import com.example.irrigation.entity.ActionIrrigation;
import com.example.irrigation.entity.Parcelle;
import com.example.irrigation.entity.StatutAction;
import com.example.irrigation.exception.RessourceIntrouvableException;
import com.example.irrigation.repository.ActionIrrigationRepository;
import com.example.irrigation.repository.ParcelleRepository;

/**
 * Decision par seuils avec hysteresis :
 * humidite < min : on demarre l'arrosage ;
 * humidite >= max : on l'arrete ;
 * entre les deux : on garde l'etat actuel, ce qui evite les demarrages et arrets repetes.
 */
@Service
public class DecisionService {

	private final ParcelleRepository parcelleRepository;
	private final ActionIrrigationRepository actionRepository;
	private final double debit;

	public DecisionService(ParcelleRepository parcelleRepository, ActionIrrigationRepository actionRepository,
			@Value("${irrigation.debit-litres-par-m2-par-minute}") double debit) {
		this.parcelleRepository = parcelleRepository;
		this.actionRepository = actionRepository;
		this.debit = debit;
	}

	@Transactional
	public EvaluationResponse decider(Long parcelleId, double humidite) {
		Parcelle parcelle = parcelleRepository.trouverAvecVerrou(parcelleId)
				.orElseThrow(() -> new RessourceIntrouvableException("Parcelle " + parcelleId + " introuvable"));
		Optional<ActionIrrigation> enCours = actionRepository
				.findFirstByParcelleIdAndStatut(parcelleId, StatutAction.EN_COURS);

		if (enCours.isEmpty() && humidite < parcelle.getSeuilHumiditeMin()) {
			return new EvaluationResponse(parcelleId, humidite, Decision.DEMARRAGE, demarrer(parcelleId));
		}
		if (enCours.isPresent() && humidite >= parcelle.getSeuilHumiditeMax()) {
			return new EvaluationResponse(parcelleId, humidite, Decision.ARRET, arreter(enCours.get(), parcelle));
		}
		return new EvaluationResponse(parcelleId, humidite, Decision.AUCUN_CHANGEMENT, enCours.orElse(null));
	}

	private ActionIrrigation demarrer(Long parcelleId) {
		ActionIrrigation action = new ActionIrrigation();
		action.setParcelleId(parcelleId);
		action.setDateDebut(Instant.now());
		action.setStatut(StatutAction.EN_COURS);
		return actionRepository.save(action);
	}

	private ActionIrrigation arreter(ActionIrrigation action, Parcelle parcelle) {
		long secondes = Duration.between(action.getDateDebut(), Instant.now()).toSeconds();
		action.setDuree(secondes);
		action.setVolumeEau(debit * parcelle.getSuperficie() * secondes / 60);
		action.setStatut(StatutAction.TERMINEE);
		return actionRepository.save(action);
	}

}
