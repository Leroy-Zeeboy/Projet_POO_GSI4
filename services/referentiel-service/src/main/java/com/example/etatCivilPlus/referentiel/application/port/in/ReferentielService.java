package com.example.etatCivilPlus.referentiel.application.port.in;

import com.example.etatCivilPlus.referentiel.dto.ReferentielDTO;
import com.example.etatCivilPlus.referentiel.dto.ReferentielRequest;

import java.util.List;

public interface ReferentielService {
    List<ReferentielDTO> findAll();
    ReferentielDTO findById(Long id);
    List<ReferentielDTO> findByCategorie(String categorie);
    List<ReferentielDTO> findByActif(boolean actif);
    ReferentielDTO create(ReferentielRequest request);
    ReferentielDTO update(Long id, ReferentielRequest request);
    void delete(Long id);
}
