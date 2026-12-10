package com.pharmagest.controller;

import com.pharmagest.dto.StockResponse;
import com.pharmagest.model.Medicament;
import com.pharmagest.service.AlerteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alertes")
public class AlerteController {

    private final AlerteService alerteService;

    public AlerteController(AlerteService alerteService) {
        this.alerteService = alerteService;
    }

    @GetMapping("/stock-faible")
    public List<StockResponse> stockFaible() {
        return alerteService.stockFaible();
    }

    @GetMapping("/peremption")
    public List<Medicament> peremption(@RequestParam(required = false) Integer jours) {
        return alerteService.prochesPeremption(jours);
    }
}
