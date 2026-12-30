package com.example.irrigation.dto;

import java.time.Instant;

public record MesureLue(Long capteurId, Double valeur, String unite, Instant dateMesure, SourceMesure source) {
}
