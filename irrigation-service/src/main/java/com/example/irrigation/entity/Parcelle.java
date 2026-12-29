package com.example.irrigation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class Parcelle {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String nom;

	/** En metres carres. */
	@Column(nullable = false)
	private Double superficie;

	@Column(nullable = false)
	private Double seuilHumiditeMin;

	@Column(nullable = false)
	private Double seuilHumiditeMax;

	/** Capteur d'humidite installe sur la parcelle (id dans le service Capteurs). */
	@Column(nullable = false)
	private Long capteurId;

}
