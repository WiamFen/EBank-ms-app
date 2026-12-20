package net.wiam.creditservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @NotNull(message = "La décision est obligatoire (ACCEPTED ou REJECTED)")
        DecisionType decision,

        @NotBlank(message = "Le motif de la décision est obligatoire")
        @Size(max = 1000, message = "Le motif ne doit pas dépasser 1000 caractères")
        String reason) {
}
