package com.example.etatCivilPlus.document.application.port.in;

public interface ProcessDocumentGeneration {
    void traiterCommandeGeneration(DocumentGenerationRequest command);
}
