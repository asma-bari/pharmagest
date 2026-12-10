package com.pharmagest.repository;

import com.pharmagest.model.StatutVente;
import com.pharmagest.model.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VenteRepository extends JpaRepository<Vente, Long> {

    List<Vente> findByStatutAndDateVenteBetween(StatutVente statut, LocalDateTime debut, LocalDateTime fin);

    @Query("select distinct v from Vente v left join fetch v.lignes l left join fetch l.medicament order by v.dateVente desc, v.id desc")
    List<Vente> findAllAvecLignes();

    @Query("select v from Vente v left join fetch v.lignes l left join fetch l.medicament where v.id = :id")
    Optional<Vente> findByIdWithLignes(@Param("id") Long id);
}
