package com.example.capteurs.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(indexes = @Index(name = "idx_mesure_capteur_date", columnList = "capteurId, dateMesure"))
@Getter
@Setter
@NoArgsConstructor
public class Mesure {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long capteurId;

	@Column(nullable = false)
	private Double valeur;

	@Column(nullable = false)
	private String unite;

	@Column(nullable = false)
	private Instant dateMesure;

}
