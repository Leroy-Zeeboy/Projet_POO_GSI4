package cm.concourscam.paiement;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Routes du front. Le contrat (contracts/openapi/paiement-service.yaml) dit quoi répondre. */
@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    /** Hypothèse : +2376 suivi de 8 chiffres. À comparer avec le contrat. */
    private static final Pattern TELEPHONE = Pattern.compile("^\\+2376\\d{8}$");

    private final PaiementRepository paiements;
    private final CandidatureConnueRepository candidatures;
    private final MobileMoneyProvider operateurs;
    private final TraitementPaiement traitement;
    private final int minutesAvantExpiration;

    public PaiementController(PaiementRepository paiements,
                              CandidatureConnueRepository candidatures,
                              MobileMoneyProvider operateurs,
                              TraitementPaiement traitement,
                              @Value("${paiement.expiration-minutes}") int minutesAvantExpiration) {
        this.paiements = paiements;
        this.candidatures = candidatures;
        this.operateurs = operateurs;
        this.traitement = traitement;
        this.minutesAvantExpiration = minutesAvantExpiration;
    }

    // ---- POST /api/paiements ----
    @PostMapping
    public ResponseEntity<Dto.PaiementReponse> initier(@RequestBody Dto.DemandePaiement demande) {
        Utilisateur u = Utilisateur.courant();
        u.exiger("candidat");

        String telephone = Validation.nettoyer(demande.telephone());
        new Validation()
                .si(demande.candidatureId() == null, "candidatureId", "Obligatoire.")
                .si(demande.operateur() == null, "operateur", "Obligatoire.")
                .requis("telephone", telephone, 1, 20)
                .motif("telephone", telephone, TELEPHONE, "Format attendu : +2376 suivi de 8 chiffres.")
                .lever();

        // 1. Candidature inconnue OU d'un autre candidat : 404 dans les deux cas
        CandidatureConnue c = candidatures.findById(demande.candidatureId())
                .filter(x -> x.getCandidatId().equals(u.uuid()))
                .orElseThrow(() -> ApiException.introuvable("Candidature introuvable."));

        // 2. Un seul paiement EN_ATTENTE ou CONFIRME
        if (paiements.existsByCandidatureIdAndStatut(c.getCandidatureId(), StatutPaiement.CONFIRME)) {
            throw ApiException.conflit("DEJA_PAYE", "Cette candidature est déjà payée.");
        }
        if (paiements.existsByCandidatureIdAndStatut(c.getCandidatureId(), StatutPaiement.EN_ATTENTE)) {
            throw ApiException.conflit("PAIEMENT_EN_COURS", "Un paiement est déjà en cours pour cette candidature.");
        }

        // 3. Créer (le montant vient de la candidature), puis demander à l'opérateur
        Paiement nouveau = Paiement.initier(c, demande.operateur(), telephone,
                OffsetDateTime.now(), minutesAvantExpiration);
        Paiement p;
        try {
            p = paiements.saveAndFlush(nouveau); // la base refuse un doublon si deux requêtes se croisent
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflit("PAIEMENT_EN_COURS", "Un paiement est déjà en cours pour cette candidature.");
        }

        String reference;
        try {
            reference = operateurs.demanderPaiement(p.getOperateur(), telephone, p.getMontant());
        } catch (RuntimeException e) {
            p.echouer("OPERATEUR_INDISPONIBLE");
            paiements.save(p);
            throw ApiException.indisponible("OPERATEUR_INDISPONIBLE", "L'opérateur ne répond pas. Réessayez plus tard.");
        }
        p.attribuerReference(reference);
        p = paiements.save(p);

        // 4. 202 Accepted
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Dto.PaiementReponse.de(p));
    }

    // ---- GET /api/paiements ----
    @GetMapping
    public ResponseEntity<Pagination.PageReponse<Dto.PaiementReponse>> lister(
            @RequestParam(required = false) UUID candidatureId,
            @RequestParam(required = false) UUID concoursId,
            @RequestParam(required = false) StatutPaiement statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Utilisateur u = Utilisateur.courant();
        UUID candidatId = null;
        UUID etablissementId = null;
        if (u.estCandidat()) {
            candidatId = u.uuid();                 // un candidat ne voit que ses paiements
        } else if (u.estAgent()) {
            etablissementId = etablissementDe(u);  // un agent voit ceux de son établissement
        } else {
            throw ApiException.refuse("Cette action est réservée aux rôles candidat et agent.");
        }
        Pagination.verifier(page, size);

        Page<Paiement> resultat = paiements.rechercher(candidatId, etablissementId, candidatureId, concoursId,
                statut, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation")));
        List<Dto.PaiementReponse> contenu = resultat.getContent().stream().map(Dto.PaiementReponse::de).toList();
        return ResponseEntity.ok(Pagination.page(contenu, page, size, resultat.getTotalElements()));
    }

    // ---- GET /api/paiements/{paiementId} ----
    @GetMapping("/{paiementId}")
    public ResponseEntity<Dto.PaiementReponse> lire(@PathVariable UUID paiementId) {
        Paiement p = visiblePour(Utilisateur.courant(), paiementId);
        return ResponseEntity.ok(Dto.PaiementReponse.de(p));
    }

    // ---- POST /api/paiements/{paiementId}/verification ----
    @PostMapping("/{paiementId}/verification")
    public ResponseEntity<Dto.PaiementReponse> verifier(@PathVariable UUID paiementId) {
        Paiement p = visiblePour(Utilisateur.courant(), paiementId);
        if (p.getStatut().estDefinitif()) {
            return ResponseEntity.ok(Dto.PaiementReponse.de(p));
        }
        ResultatOperateur resultat = operateurs.verifier(p.getReferenceOperateur());
        Paiement maj = traitement.appliquer(p.getId(), resultat, p.getReferenceOperateur(), null);
        return ResponseEntity.ok(Dto.PaiementReponse.de(maj));
    }

    // ---- outils ----

    /** Le paiement, s'il appartient au candidat (ou à l'établissement de l'agent). Sinon 404, jamais 403. */
    private Paiement visiblePour(Utilisateur u, UUID id) {
        if (!u.estCandidat() && !u.estAgent()) {
            throw ApiException.refuse("Cette action est réservée aux rôles candidat et agent.");
        }
        Paiement p = paiements.findById(id)
                .orElseThrow(() -> ApiException.introuvable("Paiement introuvable."));
        boolean autorise = u.estCandidat()
                ? p.getCandidatId().equals(u.uuid())
                : p.getEtablissementId().equals(etablissementDe(u));
        if (!autorise) {
            throw ApiException.introuvable("Paiement introuvable.");
        }
        return p;
    }

    private static UUID etablissementDe(Utilisateur u) {
        try {
            return UUID.fromString(u.etablissementId());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw ApiException.refuse("Aucun établissement n'est associé à ce compte.");
        }
    }
}
