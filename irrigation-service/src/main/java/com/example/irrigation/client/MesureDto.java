package com.example.irrigation.client;

import java.time.Instant;

/** Copie du JSON renvoye par le service Capteurs. */
public record MesureDto(Long id, Long capteurId, Double valeur, String unite, Instant dateMesure) {
}
