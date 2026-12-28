package com.example.capteurs.controller;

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

import com.example.capteurs.dto.CapteurRequest;
import com.example.capteurs.entity.Capteur;
import com.example.capteurs.service.CapteurService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/capteurs")
@RequiredArgsConstructor
public class CapteurController {

	private final CapteurService capteurService;

	@GetMapping
	public List<Capteur> lister() {
		return capteurService.lister();
	}

	@GetMapping("/{id}")
	public Capteur trouver(@PathVariable Long id) {
		return capteurService.trouver(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Capteur creer(@Valid @RequestBody CapteurRequest request) {
		return capteurService.creer(request);
	}

	@PutMapping("/{id}")
	public Capteur modifier(@PathVariable Long id, @Valid @RequestBody CapteurRequest request) {
		return capteurService.modifier(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		capteurService.supprimer(id);
	}

}
