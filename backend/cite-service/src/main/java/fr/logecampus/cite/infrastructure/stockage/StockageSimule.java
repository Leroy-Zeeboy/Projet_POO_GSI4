package fr.logecampus.cite.infrastructure.stockage;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import fr.logecampus.cite.domaine.StockageFichiers;

/** Stockage en mémoire pour DEV et TEST (logecampus.stockage.mode=simule). */
@Component
@ConditionalOnProperty(name = "logecampus.stockage.mode", havingValue = "simule")
public class StockageSimule implements StockageFichiers {

    private final Map<String, byte[]> fichiers = new ConcurrentHashMap<>();

    @Override
    public String deposer(String dossier, String typeMime, byte[] contenu) {
        String cle = dossier + "/" + UUID.randomUUID();
        fichiers.put(cle, contenu.clone());
        return cle;
    }

    public boolean contient(String cle) {
        return fichiers.containsKey(cle);
    }
}
