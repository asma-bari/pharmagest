package com.pharmagest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record VenteRequest(
        @NotEmpty(message = "Une vente doit contenir au moins une ligne") @Valid List<LigneVenteRequest> lignes) {
}
