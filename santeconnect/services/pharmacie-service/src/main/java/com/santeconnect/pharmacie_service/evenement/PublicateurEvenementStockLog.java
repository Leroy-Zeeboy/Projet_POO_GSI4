package com.santeconnect.pharmacie_service.evenement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PublicateurEvenementStockLog implements PublicateurEvenementStock {

    private static final Logger LOG = LoggerFactory.getLogger(PublicateurEvenementStockLog.class);

    @Override
    public void publier(StockSeuilAtteint evenement) {
        LOG.warn("stock.seuil.atteint : {}", evenement);
    }
}