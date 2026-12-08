package fr.logecampus.maintenance.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.logecampus.maintenance.domaine.AccesIncidentRefuseException;
import fr.logecampus.maintenance.domaine.AucunBailActifException;
import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.IncidentRepository;
import fr.logecampus.maintenance.domaine.Photo;
import fr.logecampus.maintenance.domaine.PhotoInvalideException;
import fr.logecampus.maintenance.domaine.PublicateurEvenements;
import fr.logecampus.maintenance.domaine.StatutIncident;
import fr.logecampus.maintenance.domaine.StockagePhotos;
import fr.logecampus.maintenance.domaine.TypeIncident;

/** Cas d'utilisation : RG-13 (bail actif), propriétaire de la ressource, EF-47 (événements). */
class ServiceIncidentsTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0};

    private final Map<String, BailActif> baux = new HashMap<>();
    private final Map<String, Photo> photos = new HashMap<>();
    private final List<String> evenements = new ArrayList<>();
    private final EnMemoire depot = new EnMemoire();
    private ServiceIncidents service;

    @BeforeEach
    void preparer() {
        baux.put("etudiant-1", new BailActif("bail-1", "logement-1", "bailleur-1"));
        StockagePhotos stockage = new StockagePhotos() {
            @Override
            public void deposer(String cle, Photo photo) {
                photos.put(cle, photo);
            }

            @Override
            public Photo lire(String cle) {
                return photos.get(cle);
            }
        };
        PublicateurEvenements publicateur = new PublicateurEvenements() {
            @Override
            public void panneSignalee(Incident incident) {
                evenements.add("panne.signalee:" + incident.id());
            }

            @Override
            public void statutChange(Incident incident) {
                evenements.add("incident.statut-change:" + incident.statut());
            }
        };
        service = new ServiceIncidents(depot, id -> Optional.ofNullable(baux.get(id)), stockage, publicateur,
                Clock.fixed(Instant.parse("2026-12-06T08:00:00Z"), ZoneOffset.UTC), 5L * 1024 * 1024);
    }

    @Test
    void sans_bail_actif_aucun_incident_n_est_cree_ni_publie() {
        assertThatThrownBy(() -> service.signaler("etudiant-sans-bail", TypeIncident.AUTRE, "Porte cassée", null))
                .isInstanceOf(AucunBailActifException.class);
        assertThat(depot.donnees).isEmpty();
        assertThat(evenements).isEmpty();
    }

    @Test
    void le_signalement_prend_le_bail_de_bail_service_et_avertit_le_bailleur() {
        Incident incident = service.signaler("etudiant-1", TypeIncident.ELECTRICITE, "Plus de courant", JPEG);

        assertThat(incident.bailId()).isEqualTo("bail-1");
        assertThat(incident.bailleurId()).isEqualTo("bailleur-1");
        assertThat(incident.photoCle()).isPresent();
        assertThat(photos).containsKey(incident.photoCle().get());
        assertThat(evenements).containsExactly("panne.signalee:" + incident.id());
    }

    @Test
    void une_photo_invalide_bloque_le_signalement() {
        assertThatThrownBy(() -> service.signaler("etudiant-1", TypeIncident.AUTRE, "Vitre", "texte".getBytes()))
                .isInstanceOf(PhotoInvalideException.class);
        assertThat(depot.donnees).isEmpty();
        assertThat(evenements).isEmpty();
    }

    @Test
    void seul_le_bailleur_concerne_planifie_et_seul_le_locataire_confirme() {
        Incident incident = service.signaler("etudiant-1", TypeIncident.PLOMBERIE, "Fuite", null);

        assertThatThrownBy(() -> service.planifier(incident.id(), "autre-bailleur", "Demain", null))
                .isInstanceOf(AccesIncidentRefuseException.class);
        service.planifier(incident.id(), "bailleur-1", "Demain", null);
        service.resoudre(incident.id(), "bailleur-1", null);
        assertThatThrownBy(() -> service.confirmer(incident.id(), "bailleur-1"))
                .isInstanceOf(AccesIncidentRefuseException.class);
        Incident clos = service.confirmer(incident.id(), "etudiant-1");

        assertThat(clos.statut()).isEqualTo(StatutIncident.CONFIRME);
        assertThat(evenements).containsExactly("panne.signalee:" + incident.id(),
                "incident.statut-change:PLANIFIE", "incident.statut-change:RESOLU",
                "incident.statut-change:CONFIRME");
    }

    @Test
    void un_tiers_ne_lit_pas_l_incident() {
        Incident incident = service.signaler("etudiant-1", TypeIncident.SECURITE, "Serrure forcée", null);

        assertThat(service.lire(incident.id(), "bailleur-1")).isNotNull();
        assertThatThrownBy(() -> service.lire(incident.id(), "curieux"))
                .isInstanceOf(AccesIncidentRefuseException.class);
    }

    @Test
    void indicateurs_compte_les_ouverts_et_la_moyenne_des_delais() {
        service.signaler("etudiant-1", TypeIncident.AUTRE, "Premier", null);
        depot.delais.addAll(List.of(60L, 121L));

        ServiceIncidents.Indicateurs indicateurs = service.indicateurs();

        assertThat(indicateurs.incidentsOuverts()).isEqualTo(1);
        assertThat(indicateurs.delaiMoyenResolutionMinutes()).isEqualTo(91L);
    }

    @Test
    void sans_incident_clos_le_delai_moyen_est_absent() {
        assertThat(service.indicateurs().delaiMoyenResolutionMinutes()).isNull();
    }

    private static final class EnMemoire implements IncidentRepository {
        final Map<String, Incident> donnees = new HashMap<>();
        final List<Long> delais = new ArrayList<>();

        @Override
        public Incident enregistrer(Incident incident) {
            donnees.put(incident.id(), incident);
            return incident;
        }

        @Override
        public Optional<Incident> parId(String id) {
            return Optional.ofNullable(donnees.get(id));
        }

        @Override
        public List<Incident> duLocataire(String locataireId) {
            return donnees.values().stream().filter(i -> i.estLocataire(locataireId))
                    .sorted(Comparator.comparing(Incident::dateSignalement).reversed()).toList();
        }

        @Override
        public List<Incident> duBailleur(String bailleurId, StatutIncident statut) {
            return donnees.values().stream().filter(i -> i.estBailleur(bailleurId))
                    .filter(i -> statut == null || i.statut() == statut).toList();
        }

        @Override
        public long nombreOuverts() {
            return donnees.values().stream().filter(Incident::ouvert).count();
        }

        @Override
        public List<Long> delaisTraitementMinutes() {
            return delais;
        }
    }
}
