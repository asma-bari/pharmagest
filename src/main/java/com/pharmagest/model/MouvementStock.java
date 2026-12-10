package com.pharmagest.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mouvement_stock")
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicament_id")
    private Medicament medicament;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeMouvement type;

    @Column(nullable = false)
    private int quantite;

    @Column(nullable = false)
    private LocalDateTime dateMouvement;

    private String motif;

    public MouvementStock() {
    }

    public MouvementStock(Medicament medicament, TypeMouvement type, int quantite, String motif) {
        this.medicament = medicament;
        this.type = type;
        this.quantite = quantite;
        this.motif = motif;
        this.dateMouvement = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Medicament getMedicament() { return medicament; }
    public TypeMouvement getType() { return type; }
    public int getQuantite() { return quantite; }
    public LocalDateTime getDateMouvement() { return dateMouvement; }
    public String getMotif() { return motif; }
}
