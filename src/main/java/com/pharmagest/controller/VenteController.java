package com.pharmagest.controller;

import com.pharmagest.dto.VenteRequest;
import com.pharmagest.dto.VenteResponse;
import com.pharmagest.service.VenteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventes")
public class VenteController {

    private final VenteService venteService;

    public VenteController(VenteService venteService) {
        this.venteService = venteService;
    }

    @GetMapping
    public List<VenteResponse> lister() {
        return venteService.lister();
    }

    @GetMapping("/{id}")
    public VenteResponse trouver(@PathVariable Long id) {
        return venteService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VenteResponse creer(@Valid @RequestBody VenteRequest requete) {
        return venteService.creerVente(requete);
    }

    @PostMapping("/{id}/annuler")
    public VenteResponse annuler(@PathVariable Long id) {
        return venteService.annulerVente(id);
    }
}
