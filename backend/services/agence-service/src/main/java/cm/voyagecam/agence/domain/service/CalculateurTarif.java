package cm.voyagecam.agence.domain.service;
import cm.voyagecam.agence.domain.model.*;
import cm.voyagecam.common.BusinessException;
import java.util.EnumMap;
import java.util.Map;

public class CalculateurTarif {
    private final Map<CategoriePassager, StrategieTarif> strategies;

    public CalculateurTarif(Map<CategoriePassager, StrategieTarif> strategies) {
        this.strategies = new EnumMap<>(strategies);
    }

    public static CalculateurTarif parDefaut() {
        Map<CategoriePassager, StrategieTarif> map = new EnumMap<>(CategoriePassager.class);
        map.put(CategoriePassager.ADULTE, (tarif, classe) -> tarif.prixBase(classe));
        map.put(CategoriePassager.ENFANT, (tarif, classe) -> tarif.prixBase(classe).appliquerReductionPourcent(tarif.reductionEnfantPourcent()));
        return new CalculateurTarif(map);
    }

    public MontantFCFA calculer(TarifLigne tarif, ClasseBus classe, CategoriePassager categorie) {
        StrategieTarif strategie = strategies.get(categorie);
        if (strategie == null) throw new BusinessException(400, "CATEGORIE_INCONNUE", "Catégorie non supportée");
        return strategie.appliquer(tarif, classe);
    }
}
