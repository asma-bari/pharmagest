package com.pharmagest.service;

import com.pharmagest.exception.ResourceNotFoundException;
import com.pharmagest.model.Medicament;
import com.pharmagest.model.MouvementStock;
import com.pharmagest.model.TypeMouvement;
import com.pharmagest.repository.MedicamentRepository;
import com.pharmagest.repository.MouvementStockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MedicamentService {

    private final MedicamentRepository medicamentRepository;
    private final MouvementStockRepository mouvementRepository;

    public MedicamentService(MedicamentRepository medicamentRepository,
                             MouvementStockRepository mouvementRepository) {
        this.medicamentRepository = medicamentRepository;
        this.mouvementRepository = mouvementRepository;
    }

    public List<Medicament> lister(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return medicamentRepository.findAll(org.springframework.data.domain.Sort.by("nom"));
        }
        return medicamentRepository.findByNomContainingIgnoreCaseOrderByNomAsc(recherche.trim());
    }

    public Medicament trouver(Long id) {
        return medicamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Médicament introuvable : id = " + id));
    }

    @Transactional
    public Medicament creer(Medicament medicament) {
        medicament.setId(null);
        Medicament enregistre = medicamentRepository.save(medicament);
        if (enregistre.getQuantiteStock() > 0) {
            mouvementRepository.save(new MouvementStock(enregistre, TypeMouvement.ENTREE,
                    enregistre.getQuantiteStock(), "Stock initial"));
        }
        return enregistre;
    }

    @Transactional
    public Medicament modifier(Long id, Medicament donnees) {
        Medicament m = trouver(id);
        m.setNom(donnees.getNom());
        m.setDescription(donnees.getDescription());
        m.setCategorie(donnees.getCategorie());
        m.setPrixUnitaire(donnees.getPrixUnitaire());
        m.setSeuilAlerte(donnees.getSeuilAlerte());
        m.setDatePeremption(donnees.getDatePeremption());
        return medicamentRepository.save(m);
    }

    @Transactional
    public void supprimer(Long id) {
        Medicament m = trouver(id);
        medicamentRepository.delete(m);
        medicamentRepository.flush();
    }
}
