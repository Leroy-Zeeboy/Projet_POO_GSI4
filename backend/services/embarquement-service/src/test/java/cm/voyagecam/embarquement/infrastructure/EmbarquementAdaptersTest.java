package cm.voyagecam.embarquement.infrastructure;

import cm.voyagecam.embarquement.application.EmbarquementApplicationService;
import cm.voyagecam.embarquement.domain.model.*;
import cm.voyagecam.embarquement.infrastructure.messaging.*;
import cm.voyagecam.embarquement.infrastructure.persistence.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmbarquementAdaptersTest {

    @Mock private SpringDataBilletAutoriseRepo billetRepo;
    @Mock private SpringDataEmbarquementRepo embRepo;
    @Mock private SpringDataManifesteRepo manRepo;
    @Mock private KafkaTemplate<String, String> kafka;
    @Mock private EmbarquementApplicationService appService;

    @Test
    void teste_jpa_et_kafka_adapters() throws Exception {
        EmbarquementJpaAdapter jpa = new EmbarquementJpaAdapter(billetRepo, embRepo, manRepo);
        UUID dId = UUID.randomUUID(), bId = UUID.randomUUID();
        BilletAutorise b = new BilletAutorise(bId, dId, 2, "Luc", "qr", false);
        BilletAutoriseEntity bEnt = BilletAutoriseEntity.fromDomain(b);

        when(billetRepo.findById(bId)).thenReturn(Optional.of(bEnt));
        when(billetRepo.findByDepartIdAndAnnuleFalse(dId)).thenReturn(List.of(bEnt));
        jpa.sauvegarderBilletAutorise(b);
        assertThat(jpa.trouverBilletAutorise(bId)).isPresent();
        assertThat(jpa.listerBilletsValides(dId)).hasSize(1);

        EmbarquementPassager p = new EmbarquementPassager(UUID.randomUUID(), dId, bId, 2, "Luc", "CNI1", "677", Instant.now());
        EmbarquementEntity pEnt = EmbarquementEntity.fromDomain(p);
        when(embRepo.existsByBilletId(bId)).thenReturn(true);
        when(embRepo.save(any())).thenReturn(pEnt);
        when(embRepo.findByDepartId(dId)).thenReturn(List.of(pEnt));
        when(manRepo.findById(dId)).thenReturn(Optional.of(new ManifesteEntity(dId, false, null)));

        assertThat(jpa.estDejaEmbarque(bId)).isTrue();
        assertThat(jpa.sauvegarderEmbarquement(p).billetId()).isEqualTo(bId);
        Manifeste m = jpa.chargerManifeste(dId);
        assertThat(m.passagers()).hasSize(1);
        assertThat(jpa.sauvegarderManifeste(m).departId()).isEqualTo(dId);

        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        new EmbarquementKafkaAdapter(kafka, mapper).publierPassagerEmbarque(p);
        verify(kafka).send(eq("passager.embarque"), eq(dId.toString()), anyString());

        BilletEventsListener listener = new BilletEventsListener(appService, mapper);
        listener.onBilletEmis("{\"data\":{\"billetId\":\"" + bId + "\",\"departId\":\"" + dId + "\",\"siegeNumero\":2,\"passager\":\"Luc\",\"qr\":\"qr\"}}");
        listener.onBilletAnnule("{\"data\":{\"billetId\":\"" + bId + "\"}}");
        verify(appService).enregistrerBilletEmis(bId, dId, 2, "Luc", "qr");
        verify(appService).marquerBilletAnnule(bId);
    }
}
