package com.example.irrigation.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Derniere mesure connue de chaque capteur : utilisee quand le service Capteurs est en panne. */
@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DerniereMesure {

	@Id
	private Long capteurId;

	@Column(nullable = false)
	private Double valeur;

	@Column(nullable = false)
	private String unite;

	@Column(nullable = false)
	private Instant dateMesure;

}
