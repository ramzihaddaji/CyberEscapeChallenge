package com.cyberescape.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record SubmitAnswerRequest(
        @NotNull(message = "sessionId est obligatoire.") UUID sessionId,
        @NotBlank(message = "La réponse est obligatoire.")
        @Size(max = 500, message = "La réponse est trop longue (500 caractères max).")
        String answer) {}
