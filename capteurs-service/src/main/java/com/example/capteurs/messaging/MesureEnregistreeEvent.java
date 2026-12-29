package com.example.capteurs.messaging;

import java.time.Instant;

/** Message JSON publie sur RabbitMQ. Changer "version" si le format change. */
public record MesureEnregistreeEvent(String eventId, int version, Long mesureId, Long capteurId, Double valeur,
		String unite, Instant dateMesure) {
}
