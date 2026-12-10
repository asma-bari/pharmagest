package com.pharmagest.controller;

import com.pharmagest.model.Medicament;
import com.pharmagest.service.MedicamentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicaments")
public class MedicamentController {

    private final MedicamentService medicamentService;

    public MedicamentController(MedicamentService medicamentService) {
        this.medicamentService = medicamentService;
    }

    @GetMapping
    public List<Medicament> lister(@RequestParam(required = false) String q) {
        return medicamentService.lister(q);
    }

    @GetMapping("/{id}")
    public Medicament trouver(@PathVariable Long id) {
        return medicamentService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Medicament creer(@Valid @RequestBody Medicament medicament) {
        return medicamentService.creer(medicament);
    }

    @PutMapping("/{id}")
    public Medicament modifier(@PathVariable Long id, @Valid @RequestBody Medicament medicament) {
        return medicamentService.modifier(id, medicament);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        medicamentService.supprimer(id);
    }
}
