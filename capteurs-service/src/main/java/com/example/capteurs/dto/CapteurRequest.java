package com.example.capteurs.dto;

import java.time.LocalDate;

import com.example.capteurs.entity.EtatCapteur;
import com.example.capteurs.entity.TypeCapteur;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record CapteurRequest(
		@NotNull TypeCapteur type,
		@NotBlank String localisation,
		@NotNull EtatCapteur etat,
		@NotNull @PastOrPresent LocalDate dateInstallation) {
}
