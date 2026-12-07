package fr.logecampus.maintenance.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.IncidentRepository;
import fr.logecampus.maintenance.domaine.StatutIncident;
import fr.logecampus.maintenance.domaine.TypeIncident;

/** Persistance MongoDB réelle (Testcontainers) : aller-retour complet, tri et indicateurs. */
@DataMongoTest
@Testcontainers
@ComponentScan(basePackages = "fr.logecampus.maintenance.infrastructure.mongo",
        includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION,
                classes = org.springframework.stereotype.Repository.class))
class MongoIncidentRepositoryTest {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @DynamicPropertySource
    static void mongo(DynamicPropertyRegistry registre) {
        registre.add("spring.data.mongodb.uri", () -> mongo.getReplicaSetUrl("maintenance"));
    }

    @Autowired
    IncidentRepository depot;

    private static final Instant T0 = Instant.parse("2026-12-06T08:00:00Z");
    private static final BailActif BAIL = new BailActif("bail-1", "logement-1", "bailleur-1");

    @Test
    void aller_retour_complet_et_indicateurs() {
        Incident ancien = Incident.signaler("inc-a", BAIL, "etudiant-1", TypeIncident.PLOMBERIE, "Fuite", "incidents/inc-a", T0);
        ancien.planifier("Demain", T0.plusSeconds(86_400), T0.plusSeconds(60));
        ancien.resoudre("Réparé", T0.plusSeconds(3_600));
        ancien.confirmer(T0.plusSeconds(7_200));
        depot.enregistrer(ancien);
        depot.enregistrer(Incident.signaler("inc-b", BAIL, "etudiant-1", TypeIncident.AUTRE, "Porte",
                null, T0.plusSeconds(10_000)));

        Incident relu = depot.parId("inc-a").orElseThrow();
        assertThat(relu.statut()).isEqualTo(StatutIncident.CONFIRME);
        assertThat(relu.historique()).hasSize(4);
        assertThat(relu.photoCle()).contains("incidents/inc-a");
        assertThat(relu.reponseBailleur()).contains("Réparé");

        assertThat(depot.duLocataire("etudiant-1")).extracting(Incident::id).containsExactly("inc-b", "inc-a");
        assertThat(depot.duBailleur("bailleur-1", StatutIncident.RECU)).extracting(Incident::id).containsExactly("inc-b");
        assertThat(depot.duBailleur("autre", null)).isEmpty();
        assertThat(depot.nombreOuverts()).isEqualTo(1);
        assertThat(depot.delaisTraitementMinutes()).containsExactly(120L);
    }
}
