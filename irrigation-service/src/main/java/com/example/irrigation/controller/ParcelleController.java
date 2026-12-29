package com.example.irrigation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.irrigation.client.MesureDto;
import com.example.irrigation.dto.EvaluationResponse;
import com.example.irrigation.dto.ParcelleRequest;
import com.example.irrigation.entity.ActionIrrigation;
import com.example.irrigation.entity.Parcelle;
import com.example.irrigation.service.EvaluationService;
import com.example.irrigation.service.ParcelleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parcelles")
@RequiredArgsConstructor
public class ParcelleController {

	private final ParcelleService parcelleService;
	private final EvaluationService evaluationService;

	@GetMapping
	public List<Parcelle> lister() {
		return parcelleService.lister();
	}

	@GetMapping("/{id}")
	public Parcelle trouver(@PathVariable Long id) {
		return parcelleService.trouver(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Parcelle creer(@Valid @RequestBody ParcelleRequest request) {
		return parcelleService.creer(request);
	}

	@PutMapping("/{id}")
	public Parcelle modifier(@PathVariable Long id, @Valid @RequestBody ParcelleRequest request) {
		return parcelleService.modifier(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		parcelleService.supprimer(id);
	}

	@GetMapping("/{id}/actions")
	public List<ActionIrrigation> historique(@PathVariable Long id) {
		return parcelleService.historique(id);
	}

	@GetMapping("/{id}/mesure")
	public MesureDto derniereMesure(@PathVariable Long id) {
		return evaluationService.derniereMesure(id);
	}

	@PostMapping("/{id}/evaluer")
	public EvaluationResponse evaluer(@PathVariable Long id) {
		return evaluationService.evaluer(id);
	}

}
