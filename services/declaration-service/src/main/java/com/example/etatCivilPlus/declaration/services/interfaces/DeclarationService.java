package com.example.etatCivilPlus.declaration.services.interfaces;

import com.example.etatCivilPlus.declaration.dto.DeclarationDTO;
import com.example.etatCivilPlus.declaration.dto.DeclarationRequest;
import com.example.etatCivilPlus.declaration.dto.DeclarationSyncResult;
import com.example.etatCivilPlus.events.BusinessEvent;

import java.util.List;

public interface DeclarationService {
    List<DeclarationDTO> findAll();
    DeclarationDTO findById(Long id);
    List<DeclarationDTO> findByCitoyenId(String citoyenId);
    DeclarationDTO create(DeclarationRequest request);
    DeclarationDTO update(Long id, DeclarationRequest request);
    void delete(Long id);
    DeclarationDTO instruire(Long id);
    DeclarationDTO demanderComplement(Long id, String motif);
    DeclarationDTO valider(Long id);
    DeclarationDTO rejeter(Long id, String motif);
    DeclarationSyncResult synchroniser(DeclarationRequest request, String idempotencyKey);
    void traiterActeSigne(Long declarationId, String acteId);
    void traiterEvenementActeSigne(BusinessEvent event);
}
