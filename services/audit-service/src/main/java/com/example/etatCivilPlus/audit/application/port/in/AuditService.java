package com.example.etatCivilPlus.audit.application.port.in;


import java.util.List;
import java.util.Map;

public interface AuditService {
    Map<String, Object> enregistrer(Map<String, Object> evenement);
    List<Map<String, Object>> rechercher(String region, String typeActe, String periode);
    Map<String, Object> statistiques();
}
