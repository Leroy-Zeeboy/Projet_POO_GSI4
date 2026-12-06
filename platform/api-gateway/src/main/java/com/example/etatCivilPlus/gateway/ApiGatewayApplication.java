package com.example.etatCivilPlus.gateway;

import com.example.etatCivilPlus.security.KeycloakRealmRoleConverter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("actes", r -> r.path("/api/actes/**")
                        .uri("lb://acte-service"))
                .route("citoyens", r -> r.path("/api/citoyens/**")
                        .uri("lb://citoyen-service"))
                .route("declarations", r -> r.path("/api/declarations/**")
                        .uri("lb://declaration-service"))
                .route("documents", r -> r.path("/api/documents/**")
                        .uri("lb://document-service"))
                .route("paiements", r -> r.path("/api/paiements/**")
                        .uri("lb://paiement-service"))
                .route("verifications", r -> r.path("/api/verifications/**")
                        .uri("lb://verification-service"))
                .route("audit", r -> r.path("/api/audits/**")
                        .uri("lb://audit-service"))
                .route("referentiels", r -> r.path("/api/referentiels/**")
                        .uri("lb://referentiel-service"))
                .route("notifications", r -> r.path("/api/notifications/**")
                        .uri("lb://notification-service"))
                .build();
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt
                        .jwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(converter))))
                .build();
    }
}