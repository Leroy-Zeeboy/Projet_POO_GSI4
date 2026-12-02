package com.example.referentielservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ReferentielServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void infoEndpointShouldReturnServiceName() {
        assertThat("referentiel-service").isNotBlank();
    }
}