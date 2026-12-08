package fr.logecampus.paiement.api;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.security.oauth2.jwt.Jwt;

import fr.logecampus.paiement.api.Dtos.DecompteCautionDto;
import fr.logecampus.paiement.api.Dtos.EcheanceDto;
import fr.logecampus.paiement.api.Dtos.EcheancierDto;
import fr.logecampus.paiement.api.Dtos.PageDto;
import fr.logecampus.paiement.api.Dtos.PaiementDto;
import fr.logecampus.paiement.api.Dtos.QuittanceDto;
import fr.logecampus.paiement.api.Dtos.RetraitDto;
import fr.logecampus.paiement.application.Page;
import fr.logecampus.paiement.application.ServiceEcheancier.EcheanceVue;
import fr.logecampus.paiement.application.ServiceEcheancier.EcheancierVue;
import fr.logecampus.paiement.domaine.Decaissement;
import fr.logecampus.paiement.domaine.NumeroMasque;
import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.infrastructure.persistance.DecompteRepository.DecompteEnregistre;
import fr.logecampus.paiement.infrastructure.persistance.QuittanceRepository.Quittance;

/** Conversions domaine → DTO ; les numéros sortent toujours masqués. */
final class Convertisseur {

    private Convertisseur() {
    }

    static UUID utilisateur(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    static <T, R> PageDto<R> page(Page<T> page, Function<T, R> conversion) {
        Page<R> convertie = page.map(conversion);
        return new PageDto<>(convertie.elements(), convertie.page(), convertie.taille(), convertie.total());
    }

    static PaiementDto paiement(Paiement p) {
        return new PaiementDto(p.id(), p.type(), p.statut().name(), p.montant().valeur(), p.operateur(),
                NumeroMasque.masquer(p.numeroPayeur()), p.referenceOperateur(), p.logementId(), p.bailId(), p.periode(),
                mois(p.moisCouverts()), p.penalite().valeur(), p.quittanceNumero(), p.motifEchec(), p.creeLe(),
                p.traiteLe());
    }

    static QuittanceDto quittance(Quittance q) {
        return new QuittanceDto(q.numero(), q.paiementId(), q.type(), q.montantFcfa(), q.referenceOperateur(),
                q.logementId(), q.bailId(), mois(q.moisCouverts()), q.emiseLe(), true);
    }

    static RetraitDto retrait(Decaissement d) {
        return new RetraitDto(d.id(), d.montant().valeur(), d.statut().name(), NumeroMasque.masquer(d.numero()),
                d.operateur(), d.referenceOperateur(), d.motifEchec(), d.demandeLe(), d.traiteLe());
    }

    static EcheancierDto echeancier(EcheancierVue vue) {
        List<EcheanceDto> echeances = vue.echeances().stream().map(Convertisseur::echeance).toList();
        EcheanceDto prochaine = echeances.stream().filter(e -> !"PAYE".equals(e.statut())).findFirst().orElse(null);
        return new EcheancierDto(vue.bail().bailId(), vue.bail().loyerMensuel().valeur(),
                vue.bail().loyerMensuel().annuel().valeur(), prochaine, echeances);
    }

    private static EcheanceDto echeance(EcheanceVue v) {
        return new EcheanceDto(v.echeance().mois().toString(), v.echeance().dateEcheance(),
                v.echeance().montant().valeur(), v.penalite().valeur(), v.statut(), v.echeance().quittanceNumero());
    }

    static DecompteCautionDto decompte(DecompteEnregistre d) {
        return new DecompteCautionDto(d.bailId(), d.decompte().caution().valeur(), d.decompte().degradations().valeur(),
                d.decompte().loyersImpayes().valeur(), d.decompte().montantRestitue().valeur(), d.statut(),
                d.dateSortie(), d.dateLimiteVersement());
    }

    private static List<String> mois(List<YearMonth> mois) {
        return mois.stream().map(YearMonth::toString).toList();
    }
}
