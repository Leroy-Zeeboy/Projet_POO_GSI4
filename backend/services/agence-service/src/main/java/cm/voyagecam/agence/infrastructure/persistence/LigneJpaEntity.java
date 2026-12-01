package cm.voyagecam.agence.infrastructure.persistence;

import cm.voyagecam.agence.domain.model.*;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "lignes")
public class LigneJpaEntity {
    @Id
    private UUID id;
    @Column(name = "agence_id")
    private UUID agenceId;
    @Column(name = "ville_depart")
    private String villeDepart;
    @Column(name = "ville_arrivee")
    private String villeArrivee;
    @Column(name = "prix_classique")
    private int prixClassique;
    @Column(name = "prix_vip")
    private int prixVip;
    @Column(name = "reduction_enfant_pourcent")
    private int reductionEnfantPourcent;

    protected LigneJpaEntity() {}

    public LigneJpaEntity(UUID id, UUID agenceId, String villeDepart, String villeArrivee,
                          int prixClassique, int prixVip, int reductionEnfantPourcent) {
        this.id = id;
        this.agenceId = agenceId;
        this.villeDepart = villeDepart;
        this.villeArrivee = villeArrivee;
        this.prixClassique = prixClassique;
        this.prixVip = prixVip;
        this.reductionEnfantPourcent = reductionEnfantPourcent;
    }

    public static LigneJpaEntity fromDomain(Ligne l) {
        return new LigneJpaEntity(
                l.id(), l.agenceId(), l.villeDepart(), l.villeArrivee(),
                l.tarif().prixClassique().valeur(), l.tarif().prixVip().valeur(), l.tarif().reductionEnfantPourcent()
        );
    }

    public Ligne toDomain() {
        return new Ligne(id, agenceId, villeDepart, villeArrivee,
                new TarifLigne(MontantFCFA.de(prixClassique), MontantFCFA.de(prixVip), reductionEnfantPourcent));
    }
}
