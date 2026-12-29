package com.example.irrigation.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.irrigation.dto.ParcelleRequest;
import com.example.irrigation.entity.ActionIrrigation;
import com.example.irrigation.entity.Parcelle;
import com.example.irrigation.exception.RessourceIntrouvableException;
import com.example.irrigation.repository.ActionIrrigationRepository;
import com.example.irrigation.repository.ParcelleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParcelleService {

	private final ParcelleRepository parcelleRepository;
	private final ActionIrrigationRepository actionRepository;

	public List<Parcelle> lister() {
		return parcelleRepository.findAll();
	}

	public Parcelle trouver(Long id) {
		return parcelleRepository.findById(id)
				.orElseThrow(() -> new RessourceIntrouvableException("Parcelle " + id + " introuvable"));
	}

	public Parcelle creer(ParcelleRequest request) {
		return parcelleRepository.save(copier(request, new Parcelle()));
	}

	public Parcelle modifier(Long id, ParcelleRequest request) {
		return parcelleRepository.save(copier(request, trouver(id)));
	}

	/** Supprime la parcelle et son historique dans la meme transaction. */
	@Transactional
	public void supprimer(Long id) {
		Parcelle parcelle = trouver(id);
		actionRepository.deleteByParcelleId(id);
		parcelleRepository.delete(parcelle);
	}

	/** Historique des arrosages, le plus recent en premier. */
	public List<ActionIrrigation> historique(Long id) {
		trouver(id);
		return actionRepository.findByParcelleIdOrderByDateDebutDescIdDesc(id);
	}

	private Parcelle copier(ParcelleRequest request, Parcelle parcelle) {
		parcelle.setNom(request.nom());
		parcelle.setSuperficie(request.superficie());
		parcelle.setSeuilHumiditeMin(request.seuilHumiditeMin());
		parcelle.setSeuilHumiditeMax(request.seuilHumiditeMax());
		parcelle.setCapteurId(request.capteurId());
		return parcelle;
	}

}
