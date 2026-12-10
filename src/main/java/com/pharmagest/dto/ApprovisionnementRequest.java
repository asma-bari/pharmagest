package com.pharmagest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ApprovisionnementRequest(
        @NotNull(message = "Le médicament est obligatoire") Long medicamentId,
        @Min(value = 1, message = "La quantité doit être au moins 1") int quantite,
        String motif) {
}
