package com.example.irrigation.dto;

/** etat : CLOSED (normal), OPEN (appels bloques) ou HALF_OPEN (essai de reprise). */
public record EtatCircuit(String nom, String etat) {
}
