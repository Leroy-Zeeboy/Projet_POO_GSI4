package com.example.etatCivilPlus.audit.services.interfaces;

import com.example.etatCivilPlus.events.BusinessEvent;

import java.util.List;
import java.util.Map;

public interface AuditService {
    Map<String, Object> enregistrer(Map<String, Object> evenement);
    List<Map<String, Object>> rechercher(String region, String typeActe, String periode);
    Map<String, Object> statistiques();
    void enregistrerEvenement(BusinessEvent event);
}
