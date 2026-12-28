package com.example.capteurs.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.capteurs.dto.MesureRequest;
import com.example.capteurs.entity.Mesure;
import com.example.capteurs.service.MesureService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/capteurs/{capteurId}/mesures")
@RequiredArgsConstructor
public class MesureController {

	private final MesureService mesureService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mesure enregistrer(@PathVariable Long capteurId, @Valid @RequestBody MesureRequest request) {
		return mesureService.enregistrer(capteurId, request);
	}

	@GetMapping
	public List<Mesure> historique(@PathVariable Long capteurId) {
		return mesureService.historique(capteurId);
	}

	@GetMapping("/derniere")
	public Mesure derniere(@PathVariable Long capteurId) {
		return mesureService.derniere(capteurId);
	}

}
