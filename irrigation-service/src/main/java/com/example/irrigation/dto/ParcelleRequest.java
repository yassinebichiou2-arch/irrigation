package com.example.irrigation.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ParcelleRequest(
		@NotBlank String nom,
		@NotNull @Positive Double superficie,
		@NotNull @DecimalMin("0") @DecimalMax("100") Double seuilHumiditeMin,
		@NotNull @DecimalMin("0") @DecimalMax("100") Double seuilHumiditeMax,
		@NotNull Long capteurId) {

	@AssertTrue(message = "le seuil min doit etre inferieur au seuil max")
	public boolean isSeuilsCoherents() {
		return seuilHumiditeMin == null || seuilHumiditeMax == null || seuilHumiditeMin < seuilHumiditeMax;
	}

}
