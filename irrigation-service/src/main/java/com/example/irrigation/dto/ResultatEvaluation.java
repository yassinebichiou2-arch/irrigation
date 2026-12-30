package com.example.irrigation.dto;

import com.example.irrigation.entity.ActionIrrigation;

public record ResultatEvaluation(Long parcelleId, MesureLue mesure, Decision decision, ActionIrrigation action) {
}
