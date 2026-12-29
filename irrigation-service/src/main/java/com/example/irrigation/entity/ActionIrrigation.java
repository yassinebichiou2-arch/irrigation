package com.example.irrigation.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ActionIrrigation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long parcelleId;

	@Column(nullable = false)
	private Instant dateDebut;

	/** En secondes. Vide tant que l'arrosage est en cours. */
	private Long duree;

	/** En litres. Vide tant que l'arrosage est en cours. */
	private Double volumeEau;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private StatutAction statut;

}
