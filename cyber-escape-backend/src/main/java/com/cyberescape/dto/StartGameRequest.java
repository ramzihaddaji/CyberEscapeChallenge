package com.cyberescape.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StartGameRequest(
        @NotBlank(message = "Le pseudonyme est obligatoire.")
        @Size(min = 2, max = 30, message = "Le pseudonyme doit contenir entre 2 et 30 caractères.")
        @Pattern(regexp = "^[\\p{L}0-9 _.-]+$", message = "Caractères autorisés : lettres, chiffres, espace, _ . -")
        String nickname) {}
