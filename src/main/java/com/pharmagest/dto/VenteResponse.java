package com.pharmagest.dto;

import com.pharmagest.model.StatutVente;
import com.pharmagest.model.Vente;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VenteResponse(Long id, LocalDateTime dateVente, BigDecimal montantTotal,
                            StatutVente statut, List<LigneVenteResponse> lignes) {

    public static VenteResponse from(Vente v) {
        return new VenteResponse(v.getId(), v.getDateVente(), v.getMontantTotal(), v.getStatut(),
                v.getLignes().stream().map(LigneVenteResponse::from).toList());
    }
}
