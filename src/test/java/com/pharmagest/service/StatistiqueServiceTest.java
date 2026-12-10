package com.pharmagest.service;

import com.pharmagest.dto.StatistiquesResponse;
import com.pharmagest.model.Medicament;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.repository.VenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiqueServiceTest {

    @Mock
    private MedicamentRepository medicamentRepository;
    @Mock
    private VenteRepository venteRepository;

    @InjectMocks
    private StatistiqueService statistiqueService;

    @Test
    void calculer_donneLaValeurEtLeNombreDeMedicaments() {
        Medicament a = new Medicament("A", null, "Cat", new BigDecimal("10.00"), 5, 2, null);
        Medicament b = new Medicament("B", null, "Cat", new BigDecimal("2.50"), 4, 2, null);
        when(medicamentRepository.findAll()).thenReturn(List.of(a, b));

        StatistiquesResponse s = statistiqueService.calculer();

        assertEquals(2, s.nbMedicaments());
        assertEquals(9, s.unitesEnStock());
        assertEquals(0, new BigDecimal("60.00").compareTo(s.valeurStock()));
        assertEquals(7, s.ventes7Jours().size());
        assertEquals(0, BigDecimal.ZERO.compareTo(s.chiffreAffairesJour()));
    }
}
