package com.pharmagest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AjustementRequest(
        @NotNull(message = "Le médicament est obligatoire") Long medicamentId,
        @Min(value = 0, message = "La nouvelle quantité ne peut pas être négative") int nouvelleQuantite,
        String motif) {
}
