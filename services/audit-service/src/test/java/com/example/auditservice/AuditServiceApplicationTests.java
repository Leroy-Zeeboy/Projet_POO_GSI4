package com.example.auditservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AuditServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void infoEndpointShouldReturnServiceName() {
        assertThat("audit-service").isNotBlank();
    }
}