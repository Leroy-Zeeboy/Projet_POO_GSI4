package com.example.etatCivilPlus.declaration.application.port.in;

public interface ProcessSignedAct {
    void traiterActeSigne(Long declarationId, String acteId);
}
