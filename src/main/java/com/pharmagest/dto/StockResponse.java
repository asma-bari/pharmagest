package com.pharmagest.dto;

import com.pharmagest.model.Medicament;

import java.time.LocalDate;

public record StockResponse(Long id, String nom, String categorie, int quantiteStock,
                            int seuilAlerte, LocalDate datePeremption, String niveau) {

    public static StockResponse from(Medicament m) {
        String niveau;
        if (m.getQuantiteStock() == 0) {
            niveau = "RUPTURE";
        } else if (m.getQuantiteStock() <= m.getSeuilAlerte()) {
            niveau = "FAIBLE";
        } else {
            niveau = "OK";
        }
        return new StockResponse(m.getId(), m.getNom(), m.getCategorie(), m.getQuantiteStock(),
                m.getSeuilAlerte(), m.getDatePeremption(), niveau);
    }
}
