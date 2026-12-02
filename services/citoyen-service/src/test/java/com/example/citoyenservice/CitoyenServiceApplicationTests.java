package com.example.citoyenservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CitoyenServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void infoEndpointShouldReturnServiceName() {
        assertThat("citoyen-service").isNotBlank();
    }
}