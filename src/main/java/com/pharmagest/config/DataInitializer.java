package com.pharmagest.config;

import com.pharmagest.model.Medicament;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.service.MedicamentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDonnees(MedicamentRepository repository, MedicamentService service) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            LocalDate dans1An = LocalDate.now().plusYears(1);
            service.creer(new Medicament("Doliprane 1000 mg", "Paracétamol - douleur et fièvre", "Antalgique",
                    new BigDecimal("12.50"), 80, 20, dans1An));
            service.creer(new Medicament("Amoxicilline 500 mg", "Antibiotique à large spectre", "Antibiotique",
                    new BigDecimal("35.00"), 8, 15, dans1An));
            service.creer(new Medicament("Ibuprofène 400 mg", "Anti-inflammatoire", "Anti-inflammatoire",
                    new BigDecimal("18.90"), 45, 15, dans1An));
            service.creer(new Medicament("Vitamine C 1000", "Complément alimentaire", "Vitamines",
                    new BigDecimal("42.00"), 30, 10, LocalDate.now().plusDays(20)));
            service.creer(new Medicament("Sirop Toplexil", "Sirop contre la toux", "Toux",
                    new BigDecimal("27.50"), 0, 10, dans1An));
            service.creer(new Medicament("Spasfon", "Antispasmodique", "Digestif",
                    new BigDecimal("22.00"), 60, 15, dans1An));
            service.creer(new Medicament("Smecta", "Traitement de la diarrhée", "Digestif",
                    new BigDecimal("31.00"), 25, 10, dans1An));
            service.creer(new Medicament("Aspirine UPSA 500", "Antalgique, antipyrétique", "Antalgique",
                    new BigDecimal("15.00"), 5, 10, LocalDate.now().plusDays(10)));
        };
    }
}
