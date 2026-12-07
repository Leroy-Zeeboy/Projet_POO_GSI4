package fr.logecampus.bail.application;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataSize;

import fr.logecampus.bail.domaine.bail.Bail;
import fr.logecampus.bail.domaine.bail.EtatDesLieux;
import fr.logecampus.bail.domaine.bail.NatureEtatDesLieux;
import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.commun.FichierRefuseException;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.bail.domaine.commun.TypeFichier;
import fr.logecampus.bail.domaine.dossier.Dossier;
import fr.logecampus.bail.domaine.port.CatalogueLogements;
import fr.logecampus.bail.domaine.port.DepotBaux;
import fr.logecampus.bail.domaine.port.DocumentBail;
import fr.logecampus.bail.domaine.port.PublicationEvenements;
import fr.logecampus.bail.domaine.port.StockagePhotos;
import fr.logecampus.bail.domaine.port.VerificationOtp;
import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;

/** Bail numérique : brouillon, PDF, signature OTP, états des lieux, retard, résiliation, fin (EF-33, 34, 39, 42, 43, 54). */
@Service
public class ServiceBaux {

    private static final Set<TypeFichier> IMAGES = Set.of(TypeFichier.JPEG, TypeFichier.PNG, TypeFichier.WEBP);

    private final DepotBaux depot;
    private final ServiceDossiers dossiers;
    private final ServiceReservations reservations;
    private final CatalogueLogements catalogue;
    private final VerificationOtp otp;
    private final DocumentBail document;
    private final StockagePhotos photos;
    private final PublicationEvenements evenements;
    private final Horloge horloge;
    private final Period preavis;
    private final int photosMax;
    private final long tailleMax;

    public ServiceBaux(DepotBaux depot, ServiceDossiers dossiers, ServiceReservations reservations,
            CatalogueLogements catalogue, VerificationOtp otp, DocumentBail document, StockagePhotos photos,
            PublicationEvenements evenements, Horloge horloge,
            @Value("${logecampus.bail.preavis:P30D}") Period preavis,
            @Value("${logecampus.etats-des-lieux.photos-max:10}") int photosMax,
            @Value("${logecampus.etats-des-lieux.taille-max:5MB}") DataSize tailleMax) {
        this.depot = depot;
        this.dossiers = dossiers;
        this.reservations = reservations;
        this.catalogue = catalogue;
        this.otp = otp;
        this.document = document;
        this.photos = photos;
        this.evenements = evenements;
        this.horloge = horloge;
        this.preavis = preavis;
        this.photosMax = photosMax;
        this.tailleMax = tailleMax.toBytes();
    }

    /** EF-33, RG-08 : après acceptation du dossier ; loyer et caution repris du logement. */
    @Transactional
    public Bail preparer(UUID bailleurId, UUID dossierId, int dureeMois, LocalDate dateDebut, long penaliteFcfa) {
        Dossier dossier = dossiers.trouver(dossierId);
        dossiers.marquerBailPrepare(dossier, bailleurId);
        if (depot.enCoursSurLogement(dossier.logementId())
                || reservations.reserveParUnAutre(dossier.logementId(), dossier.etudiantId())) {
            throw new ConflitException("Ce logement est déjà réservé ou loué par un autre étudiant (RG-07).");
        }
        CatalogueLogements.ConditionsLogement logement = catalogue.conditions(dossier.logementId());
        MontantFcfa caution = logement.caution() == null ? MontantFcfa.ZERO : logement.caution();
        Bail bail = Bail.preparer(UUID.randomUUID(), dossier.logementId(), dossierId, dossier.etudiantId(), bailleurId,
                logement.titre(), logement.loyerMensuel(), caution, dureeMois, dateDebut, MontantFcfa.de(penaliteFcfa),
                horloge.maintenant());
        depot.creer(bail);
        return bail;
    }

    @Transactional(readOnly = true)
    public Bail lire(UUID bailId, UUID utilisateur) {
        Bail bail = trouver(bailId);
        bail.partie(utilisateur);
        return bail;
    }

    @Transactional(readOnly = true)
    public List<Bail> mesBaux(UUID utilisateur) {
        return depot.duUtilisateur(utilisateur);
    }

    @Transactional(readOnly = true)
    public byte[] pdf(UUID bailId, UUID utilisateur) {
        return document.generer(lire(bailId, utilisateur));
    }

    @Transactional
    public Bail envoyerEnSignature(UUID bailId, UUID bailleurId) {
        Bail bail = trouver(bailId);
        bail.envoyerEnSignature(bailleurId);
        depot.mettreAJour(bail);
        return bail;
    }

    /** EF-34 : OTP vérifié par utilisateur-service, signature horodatée ; bail.signe après la seconde. */
    @Transactional
    public Bail signer(UUID bailId, UUID utilisateur, UUID otpId, String code) {
        Bail bail = trouver(bailId);
        bail.partie(utilisateur);
        bail.etat().signer();
        Instant horodatage = otp.consommer(otpId, code, utilisateur, bailId);
        boolean complet = bail.signer(utilisateur, horodatage);
        if (complet && reservations.convertirEnBail(bail.logementId(), bail.etudiantId())) {
            bail.enregistrerCautionPayee(horodatage);
        }
        depot.mettreAJour(bail);
        if (complet) {
            evenements.publier(Topics.BAIL_SIGNE, bailId.toString(), new Evenements.BailSigne(bailId,
                    bail.logementId(), bail.etudiantId(), bail.bailleurId(), bail.loyerMensuel().valeur(),
                    bail.caution().valeur(), bail.dateDebut(), bail.dureeMois(), bail.penaliteRetard().valeur()));
        }
        return bail;
    }

    @Transactional(readOnly = true)
    public List<EtatDesLieux> etatsDesLieux(UUID bailId, UUID utilisateur) {
        lire(bailId, utilisateur);
        return depot.etatsDesLieux(bailId);
    }

    /** EF-54 : entrée à la remise des clés, sortie en fin de bail, photos (images seulement). */
    @Transactional
    public EtatDesLieux enregistrerEtatDesLieux(UUID bailId, UUID bailleurId, NatureEtatDesLieux nature,
            String observations, long degradationsFcfa, Instant realiseLe, List<Fichier> fichiers) {
        Bail bail = trouver(bailId);
        bail.verifierBailleur(bailleurId);
        boolean possible = nature == NatureEtatDesLieux.ENTREE ? bail.etat().etatDesLieuxEntreePossible()
                : bail.etat().etatDesLieuxSortiePossible();
        if (!possible) {
            throw bail.etat().interdit("enregistrer l'état des lieux " + nature.name().toLowerCase());
        }
        if (depot.etatsDesLieux(bailId).stream().anyMatch(e -> e.nature() == nature)) {
            throw new ConflitException("L'état des lieux " + nature.name().toLowerCase() + " existe déjà.");
        }
        if (fichiers.size() > photosMax) {
            throw new ConflitException("Un état des lieux compte au plus " + photosMax + " photos.");
        }
        UUID id = UUID.randomUUID();
        List<String> cles = new ArrayList<>();
        for (Fichier fichier : fichiers) {
            if (fichier.contenu().length > tailleMax) {
                throw FichierRefuseException.tropLourd(tailleMax);
            }
            TypeFichier type = TypeFichier.detecter(fichier.contenu()).filter(IMAGES::contains)
                    .orElseThrow(FichierRefuseException::typeRefuse);
            String cle = "etats-des-lieux/" + bailId + "/" + id + "-" + cles.size();
            photos.deposer(cle, fichier.contenu(), type.typeMime());
            cles.add(cle);
        }
        EtatDesLieux etat = new EtatDesLieux(id, bailId, nature, observations, MontantFcfa.de(degradationsFcfa),
                realiseLe, cles);
        depot.ajouterEtatDesLieux(etat);
        return etat;
    }

    /** EF-43 : l'une ou l'autre partie demande une résiliation anticipée ; préavis en configuration. */
    @Transactional
    public Bail demanderResiliation(UUID bailId, UUID utilisateur, LocalDate dateSouhaitee) {
        Bail bail = trouver(bailId);
        bail.demanderResiliation(utilisateur, dateSouhaitee, horloge.aujourdhui(), preavis, horloge.maintenant());
        depot.mettreAJour(bail);
        return bail;
    }

    /** EF-42, RG-12 : exige l'état des lieux de sortie ; bail.termine porte les dégradations constatées. */
    @Transactional
    public Bail terminer(UUID bailId, UUID bailleurId, LocalDate dateSortie) {
        Bail bail = trouver(bailId);
        bail.verifierBailleur(bailleurId);
        EtatDesLieux sortie = depot.etatsDesLieux(bailId).stream()
                .filter(e -> e.nature() == NatureEtatDesLieux.SORTIE).findFirst()
                .orElseThrow(() -> new ConflitException("L'état des lieux de sortie est obligatoire avant la fin du bail."));
        bail.terminer(dateSortie, horloge.maintenant());
        depot.mettreAJour(bail);
        evenements.publier(Topics.BAIL_TERMINE, bailId.toString(),
                new Evenements.BailTermine(bailId, sortie.degradations().valeur(), dateSortie));
        return bail;
    }

    /** loyer.en-retard (EF-39). */
    @Transactional
    public void loyerEnRetard(UUID bailId) {
        depot.trouver(bailId).filter(b -> b.etat().enCours()).ifPresent(bail -> {
            bail.passerEnRetard();
            depot.mettreAJour(bail);
        });
    }

    /** loyer.paye : retour à « Actif ». */
    @Transactional
    public void loyerPaye(UUID bailId) {
        depot.trouver(bailId).filter(Bail::regulariser).ifPresent(depot::mettreAJour);
    }

    /** RG-13 : maintenance-service vérifie le bail actif avant un signalement. */
    @Transactional(readOnly = true)
    public Optional<Bail> bailEnCours(UUID etudiantId) {
        return depot.enCoursDeLEtudiant(etudiantId);
    }

    public String urlPhoto(String cle) {
        return photos.url(cle);
    }

    private Bail trouver(UUID bailId) {
        return depot.trouver(bailId).orElseThrow(() -> new RessourceIntrouvableException("Bail introuvable."));
    }
}
