package cm.voyagecam.trajet.infrastructure.persistence;

import cm.voyagecam.trajet.domain.model.Depart;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "departs")
public class DepartJpaEntity {
    @Id private UUID id;
    @Column(name = "ligne_id") private UUID ligneId;
    @Column(name = "ville_depart") private String villeDepart;
    @Column(name = "ville_arrivee") private String villeArrivee;
    @Column(name = "date_depart") private Instant dateDepart;
    @Column(name = "classe_bus") private String classeBus;
    @Column(name = "nombre_sieges") private int nombreSieges;
    @Column(name = "places_disponibles") private int placesDisponibles;
    @Column(name = "prix_fcfa") private int prixFcfa;
    @Version private long version;

    protected DepartJpaEntity() {}

    public DepartJpaEntity(UUID id, UUID ligneId, String villeDepart, String villeArrivee, Instant dateDepart,
                           String classeBus, int nombreSieges, int placesDisponibles, int prixFcfa, long version) {
        this.id = id; this.ligneId = ligneId; this.villeDepart = villeDepart; this.villeArrivee = villeArrivee;
        this.dateDepart = dateDepart; this.classeBus = classeBus; this.nombreSieges = nombreSieges;
        this.placesDisponibles = placesDisponibles; this.prixFcfa = prixFcfa; this.version = version;
    }

    public static DepartJpaEntity fromDomain(Depart d) {
        return new DepartJpaEntity(d.id(), d.ligneId(), d.villeDepart(), d.villeArrivee(), d.dateDepart(),
                d.classeBus(), d.nombreSieges(), d.placesDisponibles(), d.prixFcfa(), d.version());
    }

    public Depart toDomain() {
        return new Depart(id, ligneId, villeDepart, villeArrivee, dateDepart, classeBus,
                nombreSieges, placesDisponibles, prixFcfa, version);
    }
}
