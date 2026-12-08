package com.santeconnect.pharmacie_service.exception;

public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException(int demande, int disponible) {
        super("Stock insuffisant : " + demande + " demandé(s), " + disponible + " disponible(s)");
    }
}