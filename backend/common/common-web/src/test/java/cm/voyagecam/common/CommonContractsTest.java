package cm.voyagecam.common;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommonContractsTest {

    @Test
    void apiError_et_envelope_respectent_le_format_charte() {
        ApiError err = ApiError.of(409, "SIEGE_DEJA_BLOQUE", "Ce siège est déjà réservé", "/api/v1/departs/1/sieges");
        assertThat(err.status()).isEqualTo(409);
        assertThat(err.code()).isEqualTo("SIEGE_DEJA_BLOQUE");
        assertThat(err.timestamp()).isNotNull();

        EventEnvelope<String> evt = EventEnvelope.of("siege.bloque", "1.0", "payload");
        assertThat(evt.eventId()).isNotBlank();
        assertThat(evt.type()).isEqualTo("siege.bloque");
        assertThat(evt.occurredAt()).isNotNull();

        PageResponse<String> page = new PageResponse<>(List.of("A", "B"), 0, 10, 2);
        assertThat(page.content()).hasSize(2);
        assertThat(page.totalElements()).isEqualTo(2);
    }

    @Test
    void businessException_porte_un_code_metier_et_un_statut() {
        BusinessException ex = new BusinessException(400, "DEPART_FERME", "Vente fermée 30 min avant le départ");
        assertThat(ex.getStatus()).isEqualTo(400);
        assertThat(ex.getCode()).isEqualTo("DEPART_FERME");
        assertThat(ex.getMessage()).contains("30 min");

        assertThatThrownBy(() -> EventEnvelope.of(" ", "1.0", "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
