package com.santeconnect.pharmacie_service.evenement;

public record StockSeuilAtteint(String codeMedicament, long stockActuel, int seuilMinimal) { }