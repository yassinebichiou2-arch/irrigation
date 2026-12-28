package com.example.capteurs.dto;

import jakarta.validation.constraints.NotNull;

/** L'unite et la date sont fixees par le serveur. */
public record MesureRequest(@NotNull Double valeur) {
}
