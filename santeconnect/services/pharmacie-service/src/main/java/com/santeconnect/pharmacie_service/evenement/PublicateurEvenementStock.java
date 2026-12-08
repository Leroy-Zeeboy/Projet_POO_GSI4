package com.santeconnect.pharmacie_service.evenement;

public interface PublicateurEvenementStock {

    void publier(StockSeuilAtteint evenement);
}