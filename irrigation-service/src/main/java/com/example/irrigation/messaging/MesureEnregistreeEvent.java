package com.example.irrigation.messaging;

import java.time.Instant;

/** Copie du message JSON publie par Capteurs. */
public record MesureEnregistreeEvent(String eventId, int version, Long mesureId, Long capteurId, Double valeur,
		String unite, Instant dateMesure) {
}
