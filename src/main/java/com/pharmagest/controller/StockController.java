package com.pharmagest.controller;

import com.pharmagest.dto.AjustementRequest;
import com.pharmagest.dto.ApprovisionnementRequest;
import com.pharmagest.dto.MouvementResponse;
import com.pharmagest.dto.StockResponse;
import com.pharmagest.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public List<StockResponse> consulter() {
        return stockService.consulterStock();
    }

    @GetMapping("/mouvements")
    public List<MouvementResponse> mouvements(@RequestParam(required = false) Long medicamentId) {
        return stockService.listerMouvements(medicamentId);
    }

    @PostMapping("/approvisionnement")
    @ResponseStatus(HttpStatus.CREATED)
    public MouvementResponse approvisionner(@Valid @RequestBody ApprovisionnementRequest requete) {
        return stockService.approvisionner(requete);
    }

    @PostMapping("/ajustement")
    @ResponseStatus(HttpStatus.CREATED)
    public MouvementResponse ajuster(@Valid @RequestBody AjustementRequest requete) {
        return stockService.ajuster(requete);
    }
}
