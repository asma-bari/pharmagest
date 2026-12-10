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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StockService {

    private final MedicamentRepository medicamentRepository;
    private final MouvementStockRepository mouvementRepository;

    public StockService(MedicamentRepository medicamentRepository,
                        MouvementStockRepository mouvementRepository) {
        this.medicamentRepository = medicamentRepository;
        this.mouvementRepository = mouvementRepository;
    }

    public List<StockResponse> consulterStock() {
        return medicamentRepository.findAll(Sort.by("nom")).stream().map(StockResponse::from).toList();
    }

    public List<MouvementResponse> listerMouvements(Long medicamentId) {
        List<MouvementStock> mouvements = (medicamentId == null)
                ? mouvementRepository.findAllByOrderByDateMouvementDescIdDesc()
                : mouvementRepository.findByMedicamentIdOrderByDateMouvementDescIdDesc(medicamentId);
        return mouvements.stream().map(MouvementResponse::from).toList();
    }

    @Transactional
    public MouvementResponse approvisionner(ApprovisionnementRequest req) {
        Medicament m = trouverMedicament(req.medicamentId());
        m.setQuantiteStock(m.getQuantiteStock() + req.quantite());
        String motif = (req.motif() == null || req.motif().isBlank()) ? "Approvisionnement" : req.motif().trim();
        MouvementStock mv = mouvementRepository.save(
                new MouvementStock(m, TypeMouvement.ENTREE, req.quantite(), motif));
        return MouvementResponse.from(mv);
    }

    @Transactional
    public MouvementResponse ajuster(AjustementRequest req) {
        Medicament m = trouverMedicament(req.medicamentId());
        int ancienne = m.getQuantiteStock();
        int difference = req.nouvelleQuantite() - ancienne;
        if (difference == 0) {
            throw new OperationInvalideException("La quantité saisie est identique au stock actuel");
        }
        m.setQuantiteStock(req.nouvelleQuantite());
        String motif = "Ajustement inventaire : " + ancienne + " -> " + req.nouvelleQuantite();
        if (req.motif() != null && !req.motif().isBlank()) {
            motif += " (" + req.motif().trim() + ")";
        }
        MouvementStock mv = mouvementRepository.save(
                new MouvementStock(m, TypeMouvement.AJUSTEMENT, Math.abs(difference), motif));
        return MouvementResponse.from(mv);
    }

    private Medicament trouverMedicament(Long id) {
        return medicamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Médicament introuvable : id = " + id));
    }
}
