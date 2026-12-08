package fr.logecampus.logement.domaine.avis;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/** Avis d'un locataire sur un logement et son bailleur (EF-08, RG-17). */
public final class Avis {

    /** RG-02 : aucun contact direct ; 8 chiffres ou plus, espacés ou non, ressemblent à un numéro de téléphone. */
    private static final Pattern NUMERO = Pattern.compile("(?:\\d[\\s.\\-]?){8,}");

    private final UUID id;
    private final UUID logementId;
    private final UUID bailleurId;
    private final UUID etudiantId;
    private final int note;
    private final String commentaire;
    private EtatAvis etat;
    private String motifSignalement;
    private final Instant creeLe;
    private Instant signaleLe;

    public Avis(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, int note, String commentaire, EtatAvis etat,
            String motifSignalement, Instant creeLe, Instant signaleLe) {
        this.id = Objects.requireNonNull(id);
        this.logementId = Objects.requireNonNull(logementId);
        this.bailleurId = Objects.requireNonNull(bailleurId);
        this.etudiantId = Objects.requireNonNull(etudiantId);
        this.note = note;
        this.commentaire = Objects.requireNonNull(commentaire);
        this.etat = Objects.requireNonNull(etat);
        this.motifSignalement = motifSignalement;
        this.creeLe = Objects.requireNonNull(creeLe);
        this.signaleLe = signaleLe;
    }

    public static Avis deposer(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, int note, String commentaire,
            Instant maintenant) {
        if (note < 1 || note > 5) {
            throw new IllegalArgumentException("La note va de 1 à 5.");
        }
        String texte = commentaire == null ? "" : commentaire.strip();
        if (texte.isEmpty() || texte.length() > 500) {
            throw new IllegalArgumentException("Le commentaire compte de 1 à 500 caractères.");
        }
        if (NUMERO.matcher(texte).find()) {
            throw new IllegalArgumentException("Un avis ne peut pas contenir de numéro de téléphone.");
        }
        return new Avis(id, logementId, bailleurId, etudiantId, note, texte, EtatAvis.VISIBLE, null, maintenant, null);
    }

    public void signaler(String motif, Instant maintenant) {
        etat = etat.signaler();
        motifSignalement = motif;
        signaleLe = maintenant;
    }

    public void masquer() {
        etat = etat.masquer();
    }

    public void conserver() {
        etat = etat.conserver();
    }

    public UUID id() {
        return id;
    }

    public UUID logementId() {
        return logementId;
    }

    public UUID bailleurId() {
        return bailleurId;
    }

    public UUID etudiantId() {
        return etudiantId;
    }

    public int note() {
        return note;
    }

    public String commentaire() {
        return commentaire;
    }

    public EtatAvis etat() {
        return etat;
    }

    public String motifSignalement() {
        return motifSignalement;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public Instant signaleLe() {
        return signaleLe;
    }
}
