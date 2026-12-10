package com.pharmagest.controller;

import com.pharmagest.dto.StatistiquesResponse;
import com.pharmagest.service.StatistiqueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    public StatistiqueController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping
    public StatistiquesResponse statistiques() {
        return statistiqueService.calculer();
    }
}
