package com.example.irrigation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.irrigation.dto.EtatCircuit;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;

/** Montre l'etat du circuit breaker (demonstration et front-end). */
@RestController
@RequestMapping("/api/resilience")
@RequiredArgsConstructor
public class ResilienceController {

	private final CircuitBreakerRegistry circuitBreakerRegistry;

	@GetMapping
	public EtatCircuit etat() {
		return new EtatCircuit("capteurs", circuitBreakerRegistry.circuitBreaker("capteurs").getState().name());
	}

}
