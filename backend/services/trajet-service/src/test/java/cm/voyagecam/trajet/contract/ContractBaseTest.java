package cm.voyagecam.trajet.contract;

import cm.voyagecam.trajet.application.TrajetApplicationService;
import cm.voyagecam.trajet.infrastructure.web.TrajetController;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public abstract class ContractBaseTest {
    @BeforeEach
    void setup() {
        TrajetApplicationService mockService = Mockito.mock(TrajetApplicationService.class);
        when(mockService.bloquerSiege(
                eq(UUID.fromString("11111111-1111-1111-1111-111111111111")),
                eq(12),
                eq(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                any()))
                .thenReturn(Instant.parse("2026-12-24T08:10:00Z"));
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules()
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(new TrajetController(mockService))
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build());
    }
}
