package cm.voyagecam.agence.domain;

import cm.voyagecam.agence.domain.model.*;
import cm.voyagecam.agence.domain.service.CalculateurTarif;
import cm.voyagecam.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.*;

class CalculateurTarifTest {
    private final CalculateurTarif calculateur = CalculateurTarif.parDefaut();

    @ParameterizedTest
    @CsvSource({"CLASSIQUE, ADULTE, 5000", "CLASSIQUE, ENFANT, 2500", "VIP, ADULTE, 8000", "VIP, ENFANT, 4000"})
    void calcule_le_tarif_selon_la_classe_et_la_categorie(ClasseBus classe, CategoriePassager categorie, int attendu) {
        TarifLigne tarif = new TarifLigne(MontantFCFA.de(5000), MontantFCFA.de(8000), 50);
        assertThat(calculateur.calculer(tarif, classe, categorie).valeur()).isEqualTo(attendu);
    }

    @Test
    void refuse_montant_negatif_ou_tarif_incoherent() {
        assertThatThrownBy(() -> MontantFCFA.de(-100)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> MontantFCFA.de(5000).appliquerReductionPourcent(110)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> new TarifLigne(MontantFCFA.de(5000), MontantFCFA.de(4000), 50)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> new TarifLigne(MontantFCFA.de(5000), MontantFCFA.de(8000), 120)).isInstanceOf(BusinessException.class);
    }
}
