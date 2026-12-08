package fr.logecampus.utilisateur.api;

import java.util.List;

import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.bailleur.PieceJustificative;
import fr.logecampus.utilisateur.domaine.etudiant.Etudiant;

/** Domaine → DTO. Le téléphone du bailleur n'est jamais recopié, seulement sa forme masquée (RG-02). */
final class Mappeur {

    private Mappeur() {
    }

    static Dtos.CompteBailleur compte(Bailleur b) {
        return new Dtos.CompteBailleur(b.id(), b.identite().nomComplet(), b.etat(), b.motifDecision(),
                b.numeroRetraitMasque(), b.identite().operateurRetrait(), b.soumisLe(), b.decideLe());
    }

    static Dtos.DossierBailleur dossier(Bailleur b, List<PieceJustificative> pieces) {
        return new Dtos.DossierBailleur(b.id(), b.identite().nomComplet(), b.identite().typePiece(),
                b.identite().numeroPiece(), b.identite().adresse(), b.etat(), b.numeroRetraitMasque(),
                pieces.stream().map(p -> new Dtos.Piece(p.id(), p.nature(), p.typeMime(), p.deposeeLe())).toList(),
                b.soumisLe());
    }

    static Dtos.ProfilEtudiant profil(Etudiant e) {
        return new Dtos.ProfilEtudiant(e.id(), e.nomComplet(), e.campus(), e.typeLogementPrefere(),
                e.budgetMax() == null ? null : e.budgetMax().valeur(), e.etat(), e.recuNumero(), e.inscritLe());
    }
}
