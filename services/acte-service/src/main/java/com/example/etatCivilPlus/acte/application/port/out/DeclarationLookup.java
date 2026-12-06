package com.example.etatCivilPlus.acte.application.port.out;

public interface DeclarationLookup {
    Declaration findById(Long declarationId);

    record Declaration(String statut, String citoyenId) {}
}
