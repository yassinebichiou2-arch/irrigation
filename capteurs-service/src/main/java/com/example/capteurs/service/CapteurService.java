package com.example.capteurs.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.capteurs.dto.CapteurRequest;
import com.example.capteurs.entity.Capteur;
import com.example.capteurs.exception.RessourceIntrouvableException;
import com.example.capteurs.repository.CapteurRepository;
import com.example.capteurs.repository.MesureRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CapteurService {

	private final CapteurRepository capteurRepository;
	private final MesureRepository mesureRepository;

	public List<Capteur> lister() {
		return capteurRepository.findAll();
	}

	public Capteur trouver(Long id) {
		return capteurRepository.findById(id)
				.orElseThrow(() -> new RessourceIntrouvableException("Capteur " + id + " introuvable"));
	}

	public Capteur creer(CapteurRequest request) {
		return capteurRepository.save(copier(request, new Capteur()));
	}

	public Capteur modifier(Long id, CapteurRequest request) {
		return capteurRepository.save(copier(request, trouver(id)));
	}

	/** Supprime le capteur et ses mesures dans la meme transaction. */
	@Transactional
	public void supprimer(Long id) {
		Capteur capteur = trouver(id);
		mesureRepository.deleteByCapteurId(id);
		capteurRepository.delete(capteur);
	}

	private Capteur copier(CapteurRequest request, Capteur capteur) {
		capteur.setType(request.type());
		capteur.setLocalisation(request.localisation());
		capteur.setEtat(request.etat());
		capteur.setDateInstallation(request.dateInstallation());
		return capteur;
	}

}
