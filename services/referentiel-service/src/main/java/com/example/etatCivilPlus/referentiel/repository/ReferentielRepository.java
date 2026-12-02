package com.example.etatCivilPlus.referentiel.repository;

import com.example.etatCivilPlus.referentiel.model.Referentiel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferentielRepository extends JpaRepository<Referentiel, Long> {
    List<Referentiel> findByCategorie(String categorie);
    List<Referentiel> findByActif(boolean actif);
    List<Referentiel> findByCategorieAndActif(String categorie, boolean actif);
    boolean existsByCode(String code);
}