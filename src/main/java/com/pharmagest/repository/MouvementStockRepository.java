package com.pharmagest.repository;

import com.pharmagest.model.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    List<MouvementStock> findAllByOrderByDateMouvementDescIdDesc();

    List<MouvementStock> findByMedicamentIdOrderByDateMouvementDescIdDesc(Long medicamentId);
}
