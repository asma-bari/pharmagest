package com.pharmagest.service;

import com.pharmagest.dto.LigneVenteRequest;
import com.pharmagest.dto.VenteRequest;
import com.pharmagest.dto.VenteResponse;
import com.pharmagest.exception.OperationInvalideException;
import com.pharmagest.exception.StockInsuffisantException;
import com.pharmagest.model.*;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.repository.MouvementStockRepository;
import com.pharmagest.repository.VenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VenteServiceTest {

    @Mock
    private VenteRepository venteRepository;
    @Mock
    private MedicamentRepository medicamentRepository;
    @Mock
    private MouvementStockRepository mouvementRepository;

    @InjectMocks
    private VenteService venteService;

    private Medicament doliprane() {
        Medicament m = new Medicament("Doliprane 1000 mg", "Paracétamol", "Antalgique",
                new BigDecimal("12.50"), 20, 5, LocalDate.now().plusYears(1));
        m.setId(1L);
        return m;
    }

    @Test
    void creerVente_decrementeLeStockEtCalculeLeTotal() {
        Medicament m = doliprane();
        when(medicamentRepository.findById(1L)).thenReturn(Optional.of(m));
        when(venteRepository.save(any(Vente.class))).thenAnswer(inv -> inv.getArgument(0));

        VenteResponse r = venteService.creerVente(new VenteRequest(List.of(new LigneVenteRequest(1L, 3))));

        assertEquals(17, m.getQuantiteStock());
        assertEquals(0, new BigDecimal("37.50").compareTo(r.montantTotal()));
        assertEquals(StatutVente.VALIDEE, r.statut());
        verify(mouvementRepository).save(any(MouvementStock.class));
    }

    @Test
    void creerVente_regroupeLesLignesDuMemeMedicament() {
        Medicament m = doliprane();
        when(medicamentRepository.findById(1L)).thenReturn(Optional.of(m));
        when(venteRepository.save(any(Vente.class))).thenAnswer(inv -> inv.getArgument(0));

        VenteResponse r = venteService.creerVente(new VenteRequest(
                List.of(new LigneVenteRequest(1L, 2), new LigneVenteRequest(1L, 3))));

        assertEquals(1, r.lignes().size());
        assertEquals(5, r.lignes().get(0).quantite());
        assertEquals(15, m.getQuantiteStock());
    }

    @Test
    void creerVente_stockInsuffisant_leveUneExceptionSansRienEnregistrer() {
        Medicament m = doliprane();
        when(medicamentRepository.findById(1L)).thenReturn(Optional.of(m));

        assertThrows(StockInsuffisantException.class, () ->
                venteService.creerVente(new VenteRequest(List.of(new LigneVenteRequest(1L, 50)))));

        assertEquals(20, m.getQuantiteStock());
        verify(venteRepository, never()).save(any());
    }

    @Test
    void creerVente_medicamentPerime_estRefuse() {
        Medicament m = doliprane();
        m.setDatePeremption(LocalDate.now().minusDays(1));
        when(medicamentRepository.findById(1L)).thenReturn(Optional.of(m));

        assertThrows(OperationInvalideException.class, () ->
                venteService.creerVente(new VenteRequest(List.of(new LigneVenteRequest(1L, 1)))));
        verify(venteRepository, never()).save(any());
    }

    @Test
    void annulerVente_remetLeStock() {
        Medicament m = doliprane();
        m.setQuantiteStock(17);
        Vente vente = new Vente();
        vente.setId(10L);
        vente.addLigne(new LigneVente(m, 3, m.getPrixUnitaire()));
        when(venteRepository.findByIdWithLignes(10L)).thenReturn(Optional.of(vente));

        VenteResponse r = venteService.annulerVente(10L);

        assertEquals(20, m.getQuantiteStock());
        assertEquals(StatutVente.ANNULEE, r.statut());
    }

    @Test
    void annulerVente_dejaAnnulee_estRefusee() {
        Vente vente = new Vente();
        vente.setId(10L);
        vente.setStatut(StatutVente.ANNULEE);
        when(venteRepository.findByIdWithLignes(10L)).thenReturn(Optional.of(vente));

        assertThrows(OperationInvalideException.class, () -> venteService.annulerVente(10L));
    }
}
