package fr.logecampus.logement.application;

import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataSize;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.Caracteristiques;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.annonce.Photo;
import fr.logecampus.logement.domaine.commun.AccesRefuseException;
import fr.logecampus.logement.domaine.commun.ConflitException;
import fr.logecampus.logement.domaine.commun.FichierRefuseException;
import fr.logecampus.logement.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.logement.domaine.commun.TypeFichier;
import fr.logecampus.logement.domaine.port.DepotAnnonces;
import fr.logecampus.logement.domaine.port.FileRedimensionnement;
import fr.logecampus.logement.domaine.port.PublicationEvenements;
import fr.logecampus.logement.domaine.port.StockagePhotos;
import fr.logecampus.logement.domaine.port.VerificationBailleur;

/** Publication et gestion des annonces par leur bailleur (EF-09 à EF-14, EF-21 ; RG-03, RG-05, RG-15). */
@Service
public class ServiceAnnonces {

    private static final Set<TypeFichier> IMAGES = Set.of(TypeFichier.JPEG, TypeFichier.PNG, TypeFichier.WEBP);

    private final DepotAnnonces depot;
    private final VerificationBailleur verificationBailleur;
    private final StockagePhotos stockage;
    private final FileRedimensionnement redimensionnement;
    private final PublicationEvenements evenements;
    private final Clock horloge;
    private final int photosMax;
    private final long tailleMax;

    public ServiceAnnonces(DepotAnnonces depot, VerificationBailleur verificationBailleur, StockagePhotos stockage,
            FileRedimensionnement redimensionnement, PublicationEvenements evenements, Clock horloge,
            @Value("${logecampus.photos.nombre-max:6}") int photosMax,
            @Value("${logecampus.photos.taille-max:5MB}") DataSize tailleMax) {
        this.depot = depot;
        this.verificationBailleur = verificationBailleur;
        this.stockage = stockage;
        this.redimensionnement = redimensionnement;
        this.evenements = evenements;
        this.horloge = horloge;
        this.photosMax = photosMax;
        this.tailleMax = tailleMax.toBytes();
    }

    /** RG-03 : un bailleur non validé ne publie rien ; validé, il publie directement. */
    @Transactional
    public Annonce publier(UUID bailleurId, Caracteristiques caracteristiques) {
        if (!verificationBailleur.peutPublier(bailleurId)) {
            throw new AccesRefuseException("Votre compte bailleur doit être validé avant de publier (RG-03).");
        }
        Annonce annonce = Annonce.publier(UUID.randomUUID(), bailleurId, caracteristiques, horloge.instant());
        depot.creer(annonce);
        return annonce;
    }

    @Transactional
    public Annonce modifier(UUID logementId, UUID bailleurId, Caracteristiques caracteristiques) {
        Annonce annonce = annonceDuBailleur(logementId, bailleurId);
        annonce.modifier(caracteristiques);
        depot.mettreAJour(annonce);
        if (!depot.photos(logementId).isEmpty()) {
            evenements.publier(Topics.ANNONCE_MODIFIEE, logementId.toString(), Evenements.Annonce1.de(annonce));
        }
        return annonce;
    }

    /** EF-16 : copie sans photos ; elle rejoint le catalogue à sa première photo, comme une nouvelle annonce. */
    @Transactional
    public Annonce dupliquer(UUID logementId, UUID bailleurId) {
        Annonce modele = annonceDuBailleur(logementId, bailleurId);
        return publier(bailleurId, modele.caracteristiques().copie());
    }

    /** EF-16 : loyers de plusieurs annonces du bailleur, tout ou rien (une seule transaction). */
    @Transactional
    public List<Annonce> modifierLoyers(UUID bailleurId, java.util.Map<UUID, MontantFcfa> loyers) {
        List<Annonce> modifiees = new java.util.ArrayList<>();
        loyers.forEach((logementId, loyer) -> {
            Annonce annonce = annonceDuBailleur(logementId, bailleurId);
            modifiees.add(modifier(logementId, bailleurId, annonce.caracteristiques().avecLoyer(loyer)));
        });
        return modifiees;
    }

    @Transactional
    public Annonce archiver(UUID logementId, UUID bailleurId) {
        Annonce annonce = annonceDuBailleur(logementId, bailleurId);
        annonce.archiver();
        depot.mettreAJour(annonce);
        publierStatut(annonce);
        return annonce;
    }

    @Transactional(readOnly = true)
    public List<Annonce> mesAnnonces(UUID bailleurId, EtatAnnonce statut) {
        return depot.duBailleur(bailleurId, statut);
    }

    /**
     * EF-21 : fiche détaillée pour l'étudiant inscrit ; le bailleur ne lit que ses propres annonces.
     * Une annonce archivée ou suspendue n'est plus visible des étudiants.
     */
    @Transactional(readOnly = true)
    public Annonce lire(UUID logementId, UUID utilisateur, boolean etudiantInscrit) {
        Annonce annonce = trouver(logementId);
        if (annonce.bailleurId().equals(utilisateur)) {
            return annonce;
        }
        if (!etudiantInscrit) {
            throw new AccesRefuseException("Cette annonce appartient à un autre bailleur.");
        }
        if (annonce.etat() == EtatAnnonce.ARCHIVEE || annonce.etat() == EtatAnnonce.SUSPENDUE) {
            throw new RessourceIntrouvableException("Logement introuvable.");
        }
        return annonce;
    }

    @Transactional(readOnly = true)
    public Annonce trouver(UUID logementId) {
        return depot.trouver(logementId).orElseThrow(() -> new RessourceIntrouvableException("Logement introuvable."));
    }

    @Transactional(readOnly = true)
    public List<Photo> photos(UUID logementId) {
        return depot.photos(logementId);
    }

    /** EF-09, EF-13, RG-15 : images seulement (type réel), taille et nombre en configuration. */
    @Transactional
    public Photo ajouterPhoto(UUID logementId, UUID bailleurId, Fichier fichier) {
        Annonce annonce = annonceDuBailleur(logementId, bailleurId);
        annonce.etat().modifier();
        List<Photo> photos = depot.photos(logementId);
        if (photos.size() >= photosMax) {
            throw new ConflitException("Une annonce compte au plus " + photosMax + " photos.");
        }
        if (fichier.contenu().length > tailleMax) {
            throw FichierRefuseException.tropLourd(tailleMax);
        }
        TypeFichier type = TypeFichier.detecter(fichier.contenu()).filter(IMAGES::contains)
                .orElseThrow(FichierRefuseException::typeRefuse);
        UUID photoId = UUID.randomUUID();
        String cle = "logements/" + logementId + "/" + photoId + "-originale";
        stockage.deposer(cle, fichier.contenu(), type.typeMime());
        int ordre = photos.stream().mapToInt(Photo::ordre).max().orElse(0) + 1;
        Photo photo = new Photo(photoId, logementId, ordre, cle, null, null, type.typeMime(), fichier.contenu().length,
                horloge.instant());
        depot.ajouterPhoto(photo);
        redimensionnement.demander(photoId);
        // EF-09 : une annonce sans photo n'est pas indexée ; la première photo la fait entrer au catalogue.
        evenements.publier(photos.isEmpty() ? Topics.ANNONCE_PUBLIEE : Topics.ANNONCE_MODIFIEE, logementId.toString(),
                Evenements.Annonce1.de(annonce));
        return photo;
    }

    @Transactional
    public void supprimerPhoto(UUID logementId, UUID photoId, UUID bailleurId) {
        Annonce annonce = annonceDuBailleur(logementId, bailleurId);
        List<Photo> photos = depot.photos(logementId);
        Photo photo = photos.stream().filter(p -> p.id().equals(photoId)).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Photo introuvable."));
        if (photos.size() <= 1) {
            throw new ConflitException("Une annonce garde au moins une photo (EF-09).");
        }
        depot.supprimerPhoto(photoId);
        java.util.stream.Stream.of(photo.cleOriginale(), photo.cleVignette(), photo.cleMoyenne())
                .filter(java.util.Objects::nonNull).forEach(stockage::supprimer);
        evenements.publier(Topics.ANNONCE_MODIFIEE, logementId.toString(), Evenements.Annonce1.de(annonce));
    }

    void publierStatut(Annonce annonce) {
        evenements.publier(Topics.ANNONCE_STATUT_CHANGE, annonce.id().toString(),
                new Evenements.AnnonceStatutChange(annonce.id(), annonce.etat()));
    }

    private Annonce annonceDuBailleur(UUID logementId, UUID bailleurId) {
        Annonce annonce = trouver(logementId);
        annonce.verifierProprietaire(bailleurId);
        return annonce;
    }
}
