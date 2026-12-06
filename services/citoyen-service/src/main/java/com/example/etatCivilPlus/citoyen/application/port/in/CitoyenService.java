package com.example.etatCivilPlus.citoyen.application.port.in;

import com.example.etatCivilPlus.citoyen.dto.CitoyenDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenEtatCivilProjectionDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenRequest;

import java.time.LocalDate;
import java.util.List;

public interface CitoyenService {
    List<CitoyenDTO> findAll();
    CitoyenDTO findById(Long id);
    List<CitoyenEtatCivilProjectionDTO> evenementsEtatCivil(Long id);
    List<CitoyenDTO> searchByNom(String nom);
    CitoyenDTO create(CitoyenRequest request);
    CitoyenDTO update(Long id, CitoyenRequest request);
    void delete(Long id);
    List<CitoyenDTO> rechercherDoublons(String nom, LocalDate dateNaissance, String lieuNaissance);
}
