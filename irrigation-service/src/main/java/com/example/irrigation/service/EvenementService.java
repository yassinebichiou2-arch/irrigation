package com.example.irrigation.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.irrigation.dto.EvaluationResponse;
import com.example.irrigation.entity.EvenementTraite;
import com.example.irrigation.entity.Parcelle;
import com.example.irrigation.messaging.MesureEnregistreeEvent;
import com.example.irrigation.repository.EvenementTraiteRepository;
import com.example.irrigation.repository.ParcelleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EvenementService {

	private static final Logger log = LoggerFactory.getLogger(EvenementService.class);

	private final EvenementTraiteRepository evenementTraiteRepository;
	private final ParcelleRepository parcelleRepository;
	private final DecisionService decisionService;
	private final DerniereMesureService derniereMesureService;

	/** La trace du message et la decision sont enregistrees ensemble, ou pas du tout. */
	@Transactional
	public void traiter(MesureEnregistreeEvent event) {
		if (evenementTraiteRepository.existsById(event.eventId())) {
			log.info("Message {} deja traite : ignore", event.eventId());
			return;
		}
		evenementTraiteRepository.saveAndFlush(new EvenementTraite(event.eventId(), Instant.now()));

		boolean aJour = derniereMesureService.memoriser(event.capteurId(), event.valeur(), event.unite(),
				event.dateMesure());
		if (!aJour) {
			log.info("Message {} plus ancien que la derniere mesure connue : ignore", event.eventId());
			return;
		}
		if (!"%".equals(event.unite())) {
			return; // seule l'humidite declenche l'arrosage
		}
		for (Parcelle parcelle : parcelleRepository.findByCapteurId(event.capteurId())) {
			EvaluationResponse resultat = decisionService.decider(parcelle.getId(), event.valeur());
			log.info("Parcelle {} : humidite {} % -> {}", parcelle.getId(), event.valeur(), resultat.decision());
		}
	}

}
