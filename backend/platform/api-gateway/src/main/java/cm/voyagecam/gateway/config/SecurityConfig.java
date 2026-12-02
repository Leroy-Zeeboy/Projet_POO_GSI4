package cm.voyagecam.gateway.config;

import cm.voyagecam.gateway.security.KeycloakRoleConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        var roleConverter = new KeycloakRoleConverter();
        var jwtConverter = new ReactiveJwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(jwt -> Flux.fromIterable(roleConverter.convert(jwt)));

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/departs/**", "/api/v1/agences/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/agences/**", "/api/v1/lignes/**", "/api/v1/departs")
                        .hasAnyRole("ADMIN_AGENCE", "SUPER_ADMIN")
                        .pathMatchers("/api/v1/embarquements/**", "/api/v1/manifestes/**")
                        .hasAnyRole("CONTROLEUR", "ADMIN_AGENCE", "SUPER_ADMIN")
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)))
                .build();
    }
}
