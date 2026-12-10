package com.pharmagest.repository;

import com.pharmagest.model.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface MedicamentRepository extends JpaRepository<Medicament, Long> {

    List<Medicament> findByNomContainingIgnoreCaseOrderByNomAsc(String nom);

    @Query("select m from Medicament m where m.quantiteStock <= m.seuilAlerte order by m.quantiteStock asc, m.nom asc")
    List<Medicament> findStockFaible();

    List<Medicament> findByDatePeremptionBeforeOrderByDatePeremptionAsc(LocalDate date);
}
