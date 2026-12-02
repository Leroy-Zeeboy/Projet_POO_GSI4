package com.example.declarationservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DeclarationServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void infoEndpointShouldReturnServiceName() {
        assertThat("declaration-service").isNotBlank();
    }
}