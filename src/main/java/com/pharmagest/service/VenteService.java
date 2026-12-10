package com.pharmagest.service;

import com.pharmagest.dto.LigneVenteRequest;
import com.pharmagest.dto.VenteRequest;
import com.pharmagest.dto.VenteResponse;
import com.pharmagest.exception.OperationInvalideException;
import com.pharmagest.exception.ResourceNotFoundException;
import com.pharmagest.exception.StockInsuffisantException;
import com.pharmagest.model.*;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.repository.MouvementStockRepository;
import com.pharmagest.repository.VenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class VenteService {

    private static final Logger log = LoggerFactory.getLogger(VenteService.class);

    private final VenteRepository venteRepository;
    private final MedicamentRepository medicamentRepository;
    private final MouvementStockRepository mouvementRepository;

    public VenteService(VenteRepository venteRepository,
                        MedicamentRepository medicamentRepository,
                        MouvementStockRepository mouvementRepository) {
        this.venteRepository = venteRepository;
        this.medicamentRepository = medicamentRepository;
        this.mouvementRepository = mouvementRepository;
    }

    public List<VenteResponse> lister() {
        return venteRepository.findAllAvecLignes().stream().map(VenteResponse::from).toList();
    }

    public VenteResponse trouver(Long id) {
        return VenteResponse.from(chargerVente(id));
    }

    @Transactional
    public VenteResponse creerVente(VenteRequest requete) {
        Map<Long, Integer> demandes = new LinkedHashMap<>();
        for (LigneVenteRequest l : requete.lignes()) {
            demandes.merge(l.medicamentId(), l.quantite(), Integer::sum);
        }

        Vente vente = new Vente();
        vente.setDateVente(LocalDateTime.now());
        vente.setStatut(StatutVente.VALIDEE);
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> demande : demandes.entrySet()) {
            Medicament m = medicamentRepository.findById(demande.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Médicament introuvable : id = " + demande.getKey()));
            int quantite = demande.getValue();

            if (m.getDatePeremption() != null && m.getDatePeremption().isBefore(LocalDate.now())) {
                throw new OperationInvalideException("Vente refusée : « " + m.getNom() + " » est périmé");
            }
            if (m.getQuantiteStock() < quantite) {
                throw new StockInsuffisantException(m.getNom(), m.getQuantiteStock(), quantite);
            }

            m.setQuantiteStock(m.getQuantiteStock() - quantite);
            LigneVente ligne = new LigneVente(m, quantite, m.getPrixUnitaire());
            vente.addLigne(ligne);
            total = total.add(ligne.getSousTotal());

            if (m.getQuantiteStock() <= m.getSeuilAlerte()) {
                log.warn("ALERTE STOCK : « {} » est à {} unité(s) (seuil = {})",
                        m.getNom(), m.getQuantiteStock(), m.getSeuilAlerte());
            }
        }

        vente.setMontantTotal(total);
        Vente enregistree = venteRepository.save(vente);

        for (LigneVente ligne : enregistree.getLignes()) {
            mouvementRepository.save(new MouvementStock(ligne.getMedicament(), TypeMouvement.SORTIE,
                    ligne.getQuantite(), "Vente n° " + enregistree.getId()));
        }
        return VenteResponse.from(enregistree);
    }

    @Transactional
    public VenteResponse annulerVente(Long id) {
        Vente vente = chargerVente(id);
        if (vente.getStatut() == StatutVente.ANNULEE) {
            throw new OperationInvalideException("Cette vente est déjà annulée");
        }
        for (LigneVente ligne : vente.getLignes()) {
            Medicament m = ligne.getMedicament();
            m.setQuantiteStock(m.getQuantiteStock() + ligne.getQuantite());
            mouvementRepository.save(new MouvementStock(m, TypeMouvement.ENTREE,
                    ligne.getQuantite(), "Annulation de la vente n° " + vente.getId()));
        }
        vente.setStatut(StatutVente.ANNULEE);
        return VenteResponse.from(vente);
    }

    private Vente chargerVente(Long id) {
        return venteRepository.findByIdWithLignes(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vente introuvable : id = " + id));
    }
}
