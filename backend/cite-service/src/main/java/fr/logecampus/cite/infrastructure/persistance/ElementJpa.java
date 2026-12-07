package fr.logecampus.cite.infrastructure.persistance;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import fr.logecampus.cite.domaine.etatdeslieux.ElementChecklist;
import fr.logecampus.cite.domaine.etatdeslieux.EtatElement;
import fr.logecampus.commun.argent.MontantFcfa;

@Embeddable
class ElementJpa {

    String code;
    String libelle;
    String etat;
    String commentaire;
    @Column(name = "retenue_fcfa")
    long retenueFcfa;

    static ElementJpa de(ElementChecklist e) {
        ElementJpa jpa = new ElementJpa();
        jpa.code = e.code();
        jpa.libelle = e.libelle();
        jpa.etat = e.etat() == null ? null : e.etat().name();
        jpa.commentaire = e.commentaire();
        jpa.retenueFcfa = e.retenue().valeur();
        return jpa;
    }

    ElementChecklist versDomaine() {
        return new ElementChecklist(code, libelle, etat == null ? null : EtatElement.valueOf(etat), commentaire,
                MontantFcfa.de(retenueFcfa));
    }
}
