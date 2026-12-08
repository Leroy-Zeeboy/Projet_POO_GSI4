package fr.logecampus.cite.domaine.etatdeslieux;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.cite.domaine.RegleCiteException;
import fr.logecampus.commun.argent.MontantFcfa;

/** EF-54 : état des lieux d'entrée ou de sortie d'une chambre attribuée, avec checklist et photos. */
public final class EtatDesLieux {

    private final UUID id;
    private final UUID candidatureId;
    private final TypeEtatDesLieux type;
    private final Map<String, ElementChecklist> elements;
    private final List<String> photos;
    private StatutEtatDesLieux statut;
    private Instant signeLe;
    private MontantFcfa cautionRestituee;

    private EtatDesLieux(UUID id, UUID candidatureId, TypeEtatDesLieux type, List<ElementChecklist> elements,
            List<String> photos, StatutEtatDesLieux statut) {
        this.id = Objects.requireNonNull(id, "id");
        this.candidatureId = Objects.requireNonNull(candidatureId, "candidatureId");
        this.type = Objects.requireNonNull(type, "type");
        this.elements = new LinkedHashMap<>();
        elements.forEach(e -> this.elements.put(e.code(), e));
        this.photos = new ArrayList<>(photos);
        this.statut = Objects.requireNonNull(statut, "statut");
    }

    public static EtatDesLieux nouveau(UUID id, UUID candidatureId, TypeEtatDesLieux type, List<ElementChecklist> checklist) {
        if (checklist.isEmpty()) {
            throw new IllegalArgumentException("La checklist de l'état des lieux est vide.");
        }
        return new EtatDesLieux(id, candidatureId, type, checklist, List.of(), StatutEtatDesLieux.A_FAIRE);
    }

    @SuppressWarnings("java:S107")
    public static EtatDesLieux reconstituer(UUID id, UUID candidatureId, TypeEtatDesLieux type,
            List<ElementChecklist> elements, List<String> photos, StatutEtatDesLieux statut, Instant signeLe,
            MontantFcfa cautionRestituee) {
        EtatDesLieux e = new EtatDesLieux(id, candidatureId, type, elements, photos, statut);
        e.signeLe = signeLe;
        e.cautionRestituee = cautionRestituee;
        return e;
    }

    /** Renseigne un élément de la checklist ; une retenue n'a de sens qu'à la sortie. */
    public void renseigner(String code, EtatElement etat, String commentaire, MontantFcfa retenue) {
        statut = statut.modifier();
        ElementChecklist existant = elements.get(code);
        if (existant == null) {
            throw new IllegalArgumentException("Élément inconnu dans la checklist : " + code);
        }
        MontantFcfa montant = type == TypeEtatDesLieux.SORTIE && retenue != null ? retenue : MontantFcfa.ZERO;
        elements.put(code, new ElementChecklist(code, existant.libelle(), Objects.requireNonNull(etat, "etat"),
                commentaire, montant));
    }

    public void ajouterPhoto(String cle, int maximum) {
        statut = statut.modifier();
        if (photos.size() >= maximum) {
            throw new RegleCiteException("Un état des lieux compte au plus " + maximum + " photos.");
        }
        photos.add(Objects.requireNonNull(cle, "cle"));
    }

    /** Signe un état des lieux d'entrée. */
    public void signer(Instant maintenant) {
        if (type != TypeEtatDesLieux.ENTREE) {
            throw new IllegalStateException("Un état des lieux de sortie se signe avec celui d'entrée.");
        }
        verifierComplet();
        statut = statut.signer();
        signeLe = maintenant;
    }

    /** Signe l'état des lieux de sortie et calcule la caution restituée (EF-54). */
    public void signerSortie(Instant maintenant, EtatDesLieux entree, MontantFcfa caution) {
        if (type != TypeEtatDesLieux.SORTIE) {
            throw new IllegalStateException("Seul un état des lieux de sortie calcule la caution restituée.");
        }
        if (entree == null || entree.statut != StatutEtatDesLieux.SIGNE) {
            throw new RegleCiteException("L'état des lieux d'entrée doit être signé avant celui de sortie.");
        }
        verifierComplet();
        MontantFcfa restituee = CautionRestituee.calculer(caution, entree.constates(), constates());
        statut = statut.signer();
        signeLe = maintenant;
        cautionRestituee = restituee;
    }

    private void verifierComplet() {
        if (!elements.values().stream().allMatch(ElementChecklist::estRenseigne)) {
            throw new RegleCiteException("Tous les éléments de la checklist doivent être renseignés avant la signature.");
        }
    }

    private List<ElementConstate> constates() {
        return elements.values().stream().map(ElementChecklist::constate).toList();
    }

    public UUID id() {
        return id;
    }

    public UUID candidatureId() {
        return candidatureId;
    }

    public TypeEtatDesLieux type() {
        return type;
    }

    public List<ElementChecklist> elements() {
        return List.copyOf(elements.values());
    }

    public List<String> photos() {
        return List.copyOf(photos);
    }

    public StatutEtatDesLieux statut() {
        return statut;
    }

    public Instant signeLe() {
        return signeLe;
    }

    public MontantFcfa cautionRestituee() {
        return cautionRestituee;
    }
}
