package com.example.etatCivilPlus.document.services.interfaces;

import com.example.etatCivilPlus.document.dto.DocumentDTO;
import com.example.etatCivilPlus.document.dto.DocumentRequest;
import com.example.etatCivilPlus.events.BusinessCommand;

import java.util.List;
import java.util.Map;

public interface DocumentService {
    List<DocumentDTO> findAll();
    DocumentDTO findById(Long id);
    List<DocumentDTO> findByCitoyenId(String citoyenId);
    DocumentDTO create(DocumentRequest request);
    DocumentDTO update(Long id, DocumentRequest request);
    void delete(Long id);
    Map<String, Object> genererQr(Long id);
    Map<String, Object> genererPdf(Long id);
    void traiterCommandeGeneration(BusinessCommand command);
}
