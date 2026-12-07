package fr.logecampus.logement.api;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.Caracteristiques;
import fr.logecampus.logement.domaine.annonce.Photo;
import fr.logecampus.logement.domaine.annonce.Position;
import fr.logecampus.logement.domaine.port.StockagePhotos;

/** DTO ↔ domaine. Loyer annuel calculé par le serveur (× 12). */
@Component
class Mappeur {

    private final StockagePhotos stockage;

    Mappeur(StockagePhotos stockage) {
        this.stockage = stockage;
    }

    static Caracteristiques caracteristiques(Dtos.DemandeLogement d) {
        if ((d.latitude() == null) != (d.longitude() == null)) {
            throw new IllegalArgumentException("Latitude et longitude vont ensemble.");
        }
        return new Caracteristiques(d.titre(), d.type(), d.campus(), d.adresse(), d.distanceMinutes(),
                d.nombrePieces() == null ? 1 : d.nombrePieces(), MontantFcfa.de(d.loyerMensuelFcfa()),
                d.cautionFcfa() == null ? null : MontantFcfa.de(d.cautionFcfa()),
                d.placesTotal() == null ? 1 : d.placesTotal(),
                d.visiteDisponible() == null || d.visiteDisponible(), d.equipements(),
                d.latitude() == null ? null : new Position(d.latitude(), d.longitude()));
    }

    Dtos.ResumeAnnonce resume(Annonce a, List<Photo> photos) {
        Caracteristiques c = a.caracteristiques();
        return new Dtos.ResumeAnnonce(a.id(), c.titre(), c.type(), c.campus(), c.distanceMinutes(),
                c.loyerMensuel().valeur(), a.loyerAnnuel().valeur(), a.etat(), true, c.visiteDisponible(),
                a.placesRestantes(), photos.isEmpty() ? null : vignette(photos.get(0)));
    }

    Dtos.LogementDetail detail(Annonce a, List<Photo> photos) {
        Caracteristiques c = a.caracteristiques();
        return new Dtos.LogementDetail(a.id(), c.titre(), c.type(), c.campus(), c.distanceMinutes(),
                c.loyerMensuel().valeur(), a.loyerAnnuel().valeur(), a.etat(), true, c.visiteDisponible(),
                a.placesRestantes(), photos.isEmpty() ? null : vignette(photos.get(0)), c.adresse(), c.nombrePieces(),
                c.caution() == null ? null : c.caution().valeur(), a.reservationEnLigne(),
                c.equipements().stream().sorted(Comparator.naturalOrder()).toList(),
                photos.stream().map(this::photo).toList(),
                c.position() == null ? null : c.position().latitude(),
                c.position() == null ? null : c.position().longitude());
    }

    Dtos.PhotoDto photo(Photo p) {
        String moyenne = p.cleMoyenne() != null ? p.cleMoyenne() : p.cleOriginale();
        return new Dtos.PhotoDto(p.id(), p.ordre(), stockage.url(moyenne),
                p.cleVignette() == null ? null : stockage.url(p.cleVignette()));
    }

    private String vignette(Photo p) {
        return stockage.url(p.cleVignette() != null ? p.cleVignette() : p.cleOriginale());
    }
}
