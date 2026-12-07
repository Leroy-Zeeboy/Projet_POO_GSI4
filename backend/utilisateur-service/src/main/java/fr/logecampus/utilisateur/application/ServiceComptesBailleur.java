package fr.logecampus.utilisateur.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.utilisateur.domaine.audit.ActionAuditee;
import fr.logecampus.utilisateur.domaine.audit.EntreeAudit;
import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.bailleur.DecisionAdministrateur;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.IdentiteBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.NaturePiece;
import fr.logecampus.utilisateur.domaine.bailleur.PieceJustificative;
import fr.logecampus.utilisateur.domaine.commun.ConflitException;
import fr.logecampus.utilisateur.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.utilisateur.domaine.commun.TypeFichier;
import fr.logecampus.utilisateur.domaine.port.AttributionRoles;
import fr.logecampus.utilisateur.domaine.port.DepotBailleurs;
import fr.logecampus.utilisateur.domaine.port.JournalAudit;
import fr.logecampus.utilisateur.domaine.port.PublicationEvenements;
import fr.logecampus.utilisateur.domaine.port.StockagePieces;

/** Comptes bailleurs : inscription, vérification, suspension (EF-05, EF-06, EF-56, EF-58, EF-60 ; RG-03, RG-16). */
@Service
public class ServiceComptesBailleur {

    private final DepotBailleurs depot;
    private final StockagePieces stockage;
    private final JournalAudit journal;
    private final PublicationEvenements evenements;
    private final ControleFichiers controleFichiers;
    private final Clock horloge;
    private final Duration validiteUrlPiece;
    private final AttributionRoles roles;

    public ServiceComptesBailleur(DepotBailleurs depot, StockagePieces stockage, JournalAudit journal,
            PublicationEvenements evenements, ControleFichiers controleFichiers, Clock horloge,
            @Value("${logecampus.pieces.validite-url:PT5M}") Duration validiteUrlPiece, AttributionRoles roles) {
        this.depot = depot;
        this.stockage = stockage;
        this.journal = journal;
        this.evenements = evenements;
        this.controleFichiers = controleFichiers;
        this.horloge = horloge;
        this.validiteUrlPiece = validiteUrlPiece;
        this.roles = roles;
    }

    @Transactional
    public Bailleur creerCompte(UUID bailleurId, IdentiteBailleur identite, Fichier pieceIdentite, Fichier preuve) {
        if (depot.trouver(bailleurId).isPresent()) {
            throw new ConflitException("Un compte bailleur existe déjà pour cet utilisateur.");
        }
        TypeFichier typeIdentite = controleFichiers.controlerPiece(pieceIdentite);
        TypeFichier typePreuve = controleFichiers.controlerPiece(preuve);
        Instant maintenant = horloge.instant();
        Bailleur bailleur = Bailleur.inscrire(bailleurId, identite, maintenant);
        depot.creer(bailleur);
        deposer(bailleurId, NaturePiece.IDENTITE, pieceIdentite, typeIdentite, maintenant);
        deposer(bailleurId, NaturePiece.PROPRIETE_OU_MANDAT, preuve, typePreuve, maintenant);
        // En dernier : si Keycloak refuse, la transaction est annulée et aucun dossier ne reste à moitié créé.
        roles.devenirBailleur(bailleurId);
        return bailleur;
    }

    @Transactional(readOnly = true)
    public Bailleur lire(UUID bailleurId) {
        return depot.trouver(bailleurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Compte bailleur introuvable."));
    }

    @Transactional
    public Bailleur soumettreANouveau(UUID bailleurId, IdentiteBailleur corrigee, Fichier pieceIdentite, Fichier preuve) {
        Bailleur bailleur = lire(bailleurId);
        TypeFichier typeIdentite = controleFichiers.controlerPiece(pieceIdentite);
        TypeFichier typePreuve = controleFichiers.controlerPiece(preuve);
        Instant maintenant = horloge.instant();
        bailleur.soumettreANouveau(corrigee, maintenant);
        depot.mettreAJour(bailleur);
        deposer(bailleurId, NaturePiece.IDENTITE, pieceIdentite, typeIdentite, maintenant);
        deposer(bailleurId, NaturePiece.PROPRIETE_OU_MANDAT, preuve, typePreuve, maintenant);
        return bailleur;
    }

    @Transactional(readOnly = true)
    public Page<Bailleur> fileDeValidation(EtatBailleur statut, int page, int taille) {
        return new Page<>(depot.lister(statut, page, taille), page, taille, depot.compter(statut));
    }

    @Transactional(readOnly = true)
    public List<PieceJustificative> pieces(UUID bailleurId) {
        return depot.pieces(bailleurId);
    }

    /** URL signée de courte durée, pour l'administrateur seul (AGENTS.md, section 10). */
    @Transactional(readOnly = true)
    public UrlSignee urlPiece(UUID bailleurId, UUID pieceId) {
        PieceJustificative piece = depot.pieces(bailleurId).stream()
                .filter(p -> p.id().equals(pieceId))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Pièce introuvable."));
        return new UrlSignee(stockage.urlSignee(piece.cleObjet(), validiteUrlPiece),
                horloge.instant().plus(validiteUrlPiece));
    }

    @Transactional
    public Bailleur decider(UUID bailleurId, DecisionAdministrateur decision, String motif, UUID administrateur) {
        Bailleur bailleur = lire(bailleurId);
        Instant maintenant = horloge.instant();
        bailleur.decider(decision, motif, administrateur, maintenant);
        depot.mettreAJour(bailleur);
        ActionAuditee action = switch (decision) {
            case VALIDER -> ActionAuditee.BAILLEUR_VALIDE;
            case DEMANDER_CORRECTION -> ActionAuditee.BAILLEUR_CORRECTION_DEMANDEE;
            case REFUSER -> ActionAuditee.BAILLEUR_REFUSE;
        };
        journal.ajouter(new EntreeAudit(UUID.randomUUID(), action, administrateur, bailleurId,
                bailleur.motifDecision(), maintenant));
        if (decision == DecisionAdministrateur.VALIDER) {
            evenements.publier(Topics.BAILLEUR_VALIDE, bailleurId.toString(), new Evenements.BailleurValide(bailleurId));
        } else if (decision == DecisionAdministrateur.DEMANDER_CORRECTION) {
            evenements.publier(Topics.BAILLEUR_A_CORRIGER, bailleurId.toString(),
                    new Evenements.BailleurACorriger(bailleurId, bailleur.motifDecision()));
        }
        return bailleur;
    }

    @Transactional
    public Bailleur suspendre(UUID bailleurId, String motif, UUID administrateur) {
        Bailleur bailleur = lire(bailleurId);
        Instant maintenant = horloge.instant();
        bailleur.suspendre(motif, administrateur, maintenant);
        depot.mettreAJour(bailleur);
        journal.ajouter(new EntreeAudit(UUID.randomUUID(), ActionAuditee.BAILLEUR_SUSPENDU, administrateur, bailleurId,
                motif, maintenant));
        evenements.publier(Topics.BAILLEUR_SUSPENDU, bailleurId.toString(),
                new Evenements.BailleurSuspendu(bailleurId, motif));
        return bailleur;
    }

    private void deposer(UUID bailleurId, NaturePiece nature, Fichier fichier, TypeFichier type, Instant maintenant) {
        UUID pieceId = UUID.randomUUID();
        String cle = "bailleurs/" + bailleurId + "/" + nature.name().toLowerCase() + "-" + pieceId;
        stockage.deposer(cle, fichier.contenu(), type.typeMime());
        depot.ajouterPiece(new PieceJustificative(pieceId, bailleurId, nature, cle, type.typeMime(),
                fichier.contenu().length, maintenant));
    }

    public record UrlSignee(String url, Instant expireLe) {
    }
}
