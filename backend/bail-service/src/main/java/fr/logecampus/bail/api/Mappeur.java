package fr.logecampus.bail.api;

import java.util.function.Function;

import fr.logecampus.bail.domaine.bail.Bail;
import fr.logecampus.bail.domaine.bail.EtatDesLieux;
import fr.logecampus.bail.domaine.dossier.Dossier;
import fr.logecampus.bail.domaine.reservation.Reservation;
import fr.logecampus.bail.domaine.visite.Visite;

final class Mappeur {

    private Mappeur() {
    }

    static Dtos.Visite visite(Visite v) {
        return new Dtos.Visite(v.id(), v.logementId(), v.titreLogement(), v.date(), v.creneau(), v.etat(),
                v.dateReportee(), v.creneauReporte());
    }

    static Dtos.Dossier dossier(Dossier d) {
        return new Dtos.Dossier(d.id(), d.logementId(), d.titreLogement(), d.etat(), d.etat().etape(),
                d.motifDecision(), d.dateEntreeSouhaitee(), d.creeLe());
    }

    static Dtos.DossierRecu dossierRecu(Dossier d) {
        return new Dtos.DossierRecu(d.id(), d.logementId(), d.titreLogement(), d.etat(), d.etat().etape(),
                d.motifDecision(), d.dateEntreeSouhaitee(), d.creeLe(), d.nomEtudiant(), d.contactEtudiant(),
                d.message());
    }

    static Dtos.Reservation reservation(Reservation r) {
        return new Dtos.Reservation(r.id(), r.logementId(), r.titreLogement(), r.caution().valeur(), r.etat(),
                r.paiementId(), r.expireLe(), r.motifAnnulation(), r.creeLe());
    }

    static Dtos.Bail bail(Bail b) {
        return new Dtos.Bail(b.id(), b.logementId(), b.titreLogement(), b.loyerMensuel().valeur(),
                b.loyerAnnuel().valeur(), b.caution().valeur(), b.penaliteRetard().valeur(), b.dureeMois(),
                b.dateDebut(), b.etat(), b.signeEtudiantLe(), b.signeBailleurLe(), b.cautionPayee(),
                b.dateEffetResiliation(), b.dateSortie());
    }

    static Dtos.EtatDesLieux etatDesLieux(EtatDesLieux e, Function<String, String> url) {
        return new Dtos.EtatDesLieux(e.id(), e.bailId(), e.nature(), e.observations(), e.degradations().valeur(),
                e.realiseLe(), e.clesPhotos().stream().map(url).toList());
    }
}
