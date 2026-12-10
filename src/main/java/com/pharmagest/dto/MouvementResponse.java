package com.pharmagest.dto;

import com.pharmagest.model.MouvementStock;
import com.pharmagest.model.TypeMouvement;

import java.time.LocalDateTime;

public record MouvementResponse(Long id, Long medicamentId, String medicamentNom, TypeMouvement type,
                                int quantite, LocalDateTime dateMouvement, String motif) {

    public static MouvementResponse from(MouvementStock mv) {
        return new MouvementResponse(mv.getId(), mv.getMedicament().getId(), mv.getMedicament().getNom(),
                mv.getType(), mv.getQuantite(), mv.getDateMouvement(), mv.getMotif());
    }
}
