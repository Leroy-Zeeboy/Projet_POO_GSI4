package com.example.etatCivilPlus.referentiel.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.referentiel.domain.model.Referentiel;
import com.example.etatCivilPlus.referentiel.application.port.out.ReferentielStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferentielRepository extends JpaRepository<Referentiel, Long>, ReferentielStore {
    List<Referentiel> findByCategorie(String categorie);
    List<Referentiel> findByActif(boolean actif);
    List<Referentiel> findByCategorieAndActif(String categorie, boolean actif);
    boolean existsByCode(String code);
}