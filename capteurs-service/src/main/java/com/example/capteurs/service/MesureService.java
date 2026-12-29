package com.example.capteurs.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.capteurs.dto.MesureRequest;
import com.example.capteurs.entity.Capteur;
import com.example.capteurs.entity.EtatCapteur;
import com.example.capteurs.entity.Mesure;
import com.example.capteurs.entity.TypeCapteur;
import com.example.capteurs.exception.RegleMetierException;
import com.example.capteurs.exception.RessourceIntrouvableException;
import com.example.capteurs.messaging.MesurePublisher;
import com.example.capteurs.repository.MesureRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MesureService {

	private final MesureRepository mesureRepository;
	private final CapteurService capteurService;
	private final MesurePublisher mesurePublisher;

	public Mesure enregistrer(Long capteurId, MesureRequest request) {
		Capteur capteur = capteurService.trouver(capteurId);
		if (capteur.getEtat() != EtatCapteur.ACTIF) {
			throw new RegleMetierException("Le capteur " + capteurId + " n'est pas actif");
		}
		boolean humidite = capteur.getType() == TypeCapteur.HUMIDITE;
		if (humidite && (request.valeur() < 0 || request.valeur() > 100)) {
			throw new RegleMetierException("L'humidite doit etre comprise entre 0 et 100 %");
		}
		Mesure mesure = new Mesure();
		mesure.setCapteurId(capteurId);
		mesure.setValeur(request.valeur());
		mesure.setUnite(humidite ? "%" : "°C");
		mesure.setDateMesure(Instant.now());
		Mesure enregistree = mesureRepository.save(mesure);
		mesurePublisher.publier(enregistree);
		return enregistree;
	}

	/** Les 50 dernieres mesures, la plus recente en premier. */
	public List<Mesure> historique(Long capteurId) {
		capteurService.trouver(capteurId);
		return mesureRepository.findTop50ByCapteurIdOrderByDateMesureDescIdDesc(capteurId);
	}

	/** Sera appelee par Irrigation avec OpenFeign (etape 2). */
	public Mesure derniere(Long capteurId) {
		capteurService.trouver(capteurId);
		return mesureRepository.findFirstByCapteurIdOrderByDateMesureDescIdDesc(capteurId)
				.orElseThrow(() -> new RessourceIntrouvableException("Aucune mesure pour le capteur " + capteurId));
	}

}
