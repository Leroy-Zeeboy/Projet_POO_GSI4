package fr.logecampus.cite.infrastructure.persistance;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieux;
import fr.logecampus.cite.domaine.etatdeslieux.StatutEtatDesLieux;
import fr.logecampus.cite.domaine.etatdeslieux.TypeEtatDesLieux;
import fr.logecampus.commun.argent.MontantFcfa;

@Entity
@Table(name = "etat_des_lieux")
class EtatDesLieuxJpa {

    @Id
    UUID id;
    @Column(name = "candidature_id")
    UUID candidatureId;
    String type;
    String statut;
    @Column(name = "signe_le")
    Instant signeLe;
    @Column(name = "caution_restituee_fcfa")
    Long cautionRestitueeFcfa;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "etat_des_lieux_element", joinColumns = @JoinColumn(name = "etat_des_lieux_id"))
    @OrderColumn(name = "ordre")
    List<ElementJpa> elements = new ArrayList<>();
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "etat_des_lieux_photo", joinColumns = @JoinColumn(name = "etat_des_lieux_id"))
    @OrderColumn(name = "ordre")
    @Column(name = "cle")
    List<String> photos = new ArrayList<>();
    @Version
    Long version;

    void copier(EtatDesLieux e) {
        id = e.id();
        candidatureId = e.candidatureId();
        type = e.type().name();
        statut = e.statut().name();
        signeLe = e.signeLe();
        cautionRestitueeFcfa = e.cautionRestituee() == null ? null : e.cautionRestituee().valeur();
        elements.clear();
        e.elements().forEach(element -> elements.add(ElementJpa.de(element)));
        photos.clear();
        photos.addAll(e.photos());
    }

    EtatDesLieux versDomaine() {
        return EtatDesLieux.reconstituer(id, candidatureId, TypeEtatDesLieux.valueOf(type),
                elements.stream().map(ElementJpa::versDomaine).toList(), photos, StatutEtatDesLieux.valueOf(statut),
                signeLe, cautionRestitueeFcfa == null ? null : MontantFcfa.de(cautionRestitueeFcfa));
    }
}
