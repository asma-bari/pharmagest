package com.pharmagest.service;

import com.pharmagest.dto.StatistiquesResponse;
import com.pharmagest.dto.StatistiquesResponse.JourVente;
import com.pharmagest.model.Medicament;
import com.pharmagest.model.StatutVente;
import com.pharmagest.model.Vente;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.repository.VenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatistiqueService {

    private final MedicamentRepository medicamentRepository;
    private final VenteRepository venteRepository;

    public StatistiqueService(MedicamentRepository medicamentRepository, VenteRepository venteRepository) {
        this.medicamentRepository = medicamentRepository;
        this.venteRepository = venteRepository;
    }

    public StatistiquesResponse calculer() {
        LocalDate aujourdhui = LocalDate.now();

        List<Medicament> medicaments = medicamentRepository.findAll();
        BigDecimal valeurStock = medicaments.stream()
                .map(m -> m.getPrixUnitaire().multiply(BigDecimal.valueOf(m.getQuantiteStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int unites = medicaments.stream().mapToInt(Medicament::getQuantiteStock).sum();

        List<Vente> ventes = venteRepository.findByStatutAndDateVenteBetween(StatutVente.VALIDEE,
                aujourdhui.minusDays(6).atStartOfDay(), aujourdhui.plusDays(1).atStartOfDay());

        List<JourVente> jours = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate jour = aujourdhui.minusDays(i);
            BigDecimal total = ventes.stream()
                    .filter(v -> v.getDateVente().toLocalDate().equals(jour))
                    .map(Vente::getMontantTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            jours.add(new JourVente(jour, total));
        }
        long nbVentesJour = ventes.stream()
                .filter(v -> v.getDateVente().toLocalDate().equals(aujourdhui)).count();

        return new StatistiquesResponse(
                medicaments.size(),
                unites,
                valeurStock,
                nbVentesJour,
                jours.get(6).montant(),
                medicamentRepository.findStockFaible().size(),
                medicamentRepository.findByDatePeremptionBeforeOrderByDatePeremptionAsc(aujourdhui).size(),
                jours);
    }
}
