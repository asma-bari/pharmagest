package com.pharmagest.dto;

import com.pharmagest.model.LigneVente;

import java.math.BigDecimal;

public record LigneVenteResponse(Long medicamentId, String medicamentNom, int quantite,
                                 BigDecimal prixUnitaire, BigDecimal sousTotal) {

    public static LigneVenteResponse from(LigneVente l) {
        return new LigneVenteResponse(l.getMedicament().getId(), l.getMedicament().getNom(),
                l.getQuantite(), l.getPrixUnitaire(), l.getSousTotal());
    }
}
