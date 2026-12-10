package com.pharmagest.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String nomMedicament, int disponible, int demande) {
        super("Stock insuffisant pour « " + nomMedicament + " » : disponible = "
                + disponible + ", demandé = " + demande);
    }
}
