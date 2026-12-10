package com.pharmagest.service;

import com.pharmagest.dto.StockResponse;
import com.pharmagest.model.Medicament;
import com.pharmagest.repository.MedicamentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AlerteService {

    private static final Logger log = LoggerFactory.getLogger(AlerteService.class);

    private final MedicamentRepository medicamentRepository;
    private final int joursPeremptionParDefaut;

    public AlerteService(MedicamentRepository medicamentRepository,
                         @Value("${pharmagest.alerte.peremption-jours:30}") int joursPeremptionParDefaut) {
        this.medicamentRepository = medicamentRepository;
        this.joursPeremptionParDefaut = joursPeremptionParDefaut;
    }

    public List<StockResponse> stockFaible() {
        return medicamentRepository.findStockFaible().stream().map(StockResponse::from).toList();
    }

    public List<Medicament> prochesPeremption(Integer jours) {
        int nb = (jours == null) ? joursPeremptionParDefaut : jours;
        return medicamentRepository.findByDatePeremptionBeforeOrderByDatePeremptionAsc(
                LocalDate.now().plusDays(nb));
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void verifierAlertesQuotidiennes() {
        List<StockResponse> faibles = stockFaible();
        faibles.forEach(s -> log.warn("[Alerte quotidienne] {} : {} ({} / seuil {})",
                s.niveau(), s.nom(), s.quantiteStock(), s.seuilAlerte()));
        prochesPeremption(null).forEach(m -> log.warn("[Alerte quotidienne] Péremption : {} le {}",
                m.getNom(), m.getDatePeremption()));
    }
}
