package fr.logecampus.logement.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

import fr.logecampus.logement.domaine.annonce.EtatAnnonce;

/** Taux d'occupation du tableau de bord (EF-59). */
class ServiceStatistiquesTest {

    @Test
    void le_taux_rapporte_les_annonces_louees_aux_annonces_proposees() {
        assertThat(ServiceStatistiques.tauxOccupationPourcent(Map.of(EtatAnnonce.LOUEE, 1L, EtatAnnonce.PUBLIEE, 2L,
                EtatAnnonce.ARCHIVEE, 10L))).isEqualTo(33);
        assertThat(ServiceStatistiques.tauxOccupationPourcent(Map.of())).isZero();
    }
}
