package com.example.etatCivilPlus.referentiel.application.port.out;

import com.example.etatCivilPlus.referentiel.domain.model.Referentiel;

import java.util.List;
import java.util.Optional;

public interface ReferentielStore {
    List<Referentiel> findAll();
    Optional<Referentiel> findById(Long id);
    List<Referentiel> findByCategorie(String categorie);
    List<Referentiel> findByActif(boolean actif);
    boolean existsByCode(String code);
    boolean existsById(Long id);
    Referentiel save(Referentiel referentiel);
    void deleteById(Long id);
}
