package com.example.irrigation.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Memorise les messages deja traites (idempotence). */
@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EvenementTraite {

	@Id
	private String eventId;

	@Column(nullable = false)
	private Instant dateTraitement;

}
