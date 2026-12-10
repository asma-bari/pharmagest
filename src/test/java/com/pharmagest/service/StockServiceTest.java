package com.pharmagest.service;

import com.pharmagest.dto.AjustementRequest;
import com.pharmagest.dto.ApprovisionnementRequest;
import com.pharmagest.dto.MouvementResponse;
import com.pharmagest.dto.StockResponse;
import com.pharmagest.exception.OperationInvalideException;
import com.pharmagest.exception.ResourceNotFoundException;
import com.pharmagest.model.Medicament;
import com.pharmagest.model.MouvementStock;
import com.pharmagest.model.TypeMouvement;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.repository.MouvementStockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private MedicamentRepository medicamentRepository;
    @Mock
    private MouvementStockRepository mouvementRepository;

    @InjectMocks
    private StockService stockService;

    private Medicament medicament(int stock, int seuil) {
        Medicament m = new Medicament("Spasfon", "Antispasmodique", "Digestif",
                new BigDecimal("22.00"), stock, seuil, null);
        m.setId(2L);
        return m;
    }

    @Test
    void approvisionner_augmenteLeStock() {
        Medicament m = medicament(10, 5);
        when(medicamentRepository.findById(2L)).thenReturn(Optional.of(m));
        when(mouvementRepository.save(any(MouvementStock.class))).thenAnswer(inv -> inv.getArgument(0));

        MouvementResponse r = stockService.approvisionner(new ApprovisionnementRequest(2L, 40, "Livraison"));

        assertEquals(50, m.getQuantiteStock());
        assertEquals(TypeMouvement.ENTREE, r.type());
        assertEquals(40, r.quantite());
    }

    @Test
    void approvisionner_medicamentInconnu_leveNotFound() {
        when(medicamentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> stockService.approvisionner(new ApprovisionnementRequest(99L, 5, null)));
    }

    @Test
    void ajuster_corrigeLeStock() {
        Medicament m = medicament(10, 5);
        when(medicamentRepository.findById(2L)).thenReturn(Optional.of(m));
        when(mouvementRepository.save(any(MouvementStock.class))).thenAnswer(inv -> inv.getArgument(0));

        MouvementResponse r = stockService.ajuster(new AjustementRequest(2L, 7, "Casse"));

        assertEquals(7, m.getQuantiteStock());
        assertEquals(TypeMouvement.AJUSTEMENT, r.type());
        assertEquals(3, r.quantite());
    }

    @Test
    void ajuster_memeQuantite_estRefuse() {
        Medicament m = medicament(10, 5);
        when(medicamentRepository.findById(2L)).thenReturn(Optional.of(m));
        assertThrows(OperationInvalideException.class,
                () -> stockService.ajuster(new AjustementRequest(2L, 10, null)));
    }

    @Test
    void niveauDeStock_estCalculeCorrectement() {
        assertEquals("RUPTURE", StockResponse.from(medicament(0, 5)).niveau());
        assertEquals("FAIBLE", StockResponse.from(medicament(5, 5)).niveau());
        assertEquals("OK", StockResponse.from(medicament(6, 5)).niveau());
    }
}
