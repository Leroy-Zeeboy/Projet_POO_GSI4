package cm.voyagecam.agence.infrastructure.persistence;

import cm.voyagecam.agence.domain.model.Agence;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "agences")
public class AgenceJpaEntity {
    @Id
    private UUID id;
    private String nom;
    private String ville;
    private String telephone;

    protected AgenceJpaEntity() {}

    public AgenceJpaEntity(UUID id, String nom, String ville, String telephone) {
        this.id = id;
        this.nom = nom;
        this.ville = ville;
        this.telephone = telephone;
    }

    public static AgenceJpaEntity fromDomain(Agence a) {
        return new AgenceJpaEntity(a.id(), a.nom(), a.ville(), a.telephone());
    }

    public Agence toDomain() {
        return new Agence(id, nom, ville, telephone);
    }
}
