package net.wiam.creditservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreditCreateRequest(
        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "1000", message = "Le montant minimum est de 1000 MAD")
        @DecimalMax(value = "2000000", message = "Le montant maximum est de 2000000 MAD")
        BigDecimal amount,

        @NotNull(message = "La durée est obligatoire")
        @Min(value = 6, message = "La durée minimale est de 6 mois")
        @Max(value = 360, message = "La durée maximale est de 360 mois")
        Integer durationMonths) {
}
