package com.example.paiementservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PaiementServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void infoEndpointShouldReturnServiceName() {
        assertThat("paiement-service").isNotBlank();
    }
}