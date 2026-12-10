package com.pharmagest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StatistiquesResponse(
        long nbMedicaments,
        int unitesEnStock,
        BigDecimal valeurStock,
        long nbVentesJour,
        BigDecimal chiffreAffairesJour,
        int nbAlertesStock,
        int nbPerimes,
        List<JourVente> ventes7Jours) {

    public record JourVente(LocalDate date, BigDecimal montant) {
    }
}
