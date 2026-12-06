package com.example.etatCivilPlus.referentiel;

import com.example.etatCivilPlus.referentiel.infrastructure.adapter.in.rest.ReferentielController;
import com.example.etatCivilPlus.referentiel.application.port.in.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ReferentielServiceApplicationTests {
    private final ReferentielController controller =
            new ReferentielController(mock(ReferentielService.class));

    @Test
    void infoEndpointShouldReturnServiceName() {
        var response = controller.info();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("referentiel-service - Gestion des référentiels");
    }
}
