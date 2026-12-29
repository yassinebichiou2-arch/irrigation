package com.example.irrigation.dto;

import com.example.irrigation.entity.ActionIrrigation;

/** action est null si aucun arrosage n'est concerne. */
public record EvaluationResponse(Long parcelleId, double humidite, Decision decision, ActionIrrigation action) {
}
