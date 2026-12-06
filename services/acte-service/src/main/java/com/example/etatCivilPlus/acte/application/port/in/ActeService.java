package com.example.etatCivilPlus.acte.application.port.in;
import com.example.etatCivilPlus.acte.dto.ActeDTO;
import com.example.etatCivilPlus.acte.dto.ActeRequest;
import com.example.etatCivilPlus.acte.dto.MentionRequest;

import java.util.List;
import java.util.Map;

public interface ActeService {
    List<ActeDTO> findAll();
    ActeDTO findById(Long id);
    List<ActeDTO> findByCitoyenId(String citoyenId);
    ActeDTO create(ActeRequest request);
    ActeDTO update(Long id, ActeRequest request);
    void delete(Long id);
    ActeDTO signer(Long id, Map<String, String> body);
    ActeDTO revoquer(Long id);
    Map<String, Object> ajouterMention(Long id, MentionRequest request);
}
