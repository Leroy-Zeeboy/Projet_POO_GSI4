package fr.logecampus.gateway;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.header.ReferrerPolicyServerHttpHeadersWriter.ReferrerPolicy;

import reactor.core.publisher.Mono;

/**
 * La passerelle vérifie le jeton et filtre grossièrement par rôle (documentation/architecture.md, 2.1 et 3.1) ;
 * chaque service revérifie finement avec @PreAuthorize et le propriétaire de la ressource.
 * Publics : catalogue (hors espace inscrits), rappels signés des opérateurs Mobile Money, santé.
 */
@Configuration
@EnableWebFluxSecurity
public class SecuriteGatewayConfig {

    private static final String ETUDIANT = "ETUDIANT";
    private static final String ETUDIANT_INSCRIT = "ETUDIANT_INSCRIT";
    private static final String BAILLEUR = "BAILLEUR";
    private static final String GESTIONNAIRE_CITE = "GESTIONNAIRE_CITE";
    private static final String ADMIN = "ADMIN";

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .headers(h -> h
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                        .referrerPolicy(r -> r.policy(ReferrerPolicy.NO_REFERRER)))
                .authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/actuator/health/**", "/actuator/health", "/actuator/prometheus").permitAll()
                        // Les contrôles de service à service ne passent jamais par la passerelle.
                        .pathMatchers("/interne/**", "/actuator/**").denyAll()
                        .pathMatchers("/api/catalogue/inscrits/**").hasRole(ETUDIANT_INSCRIT)
                        .pathMatchers(HttpMethod.GET, "/api/catalogue/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/paiements/callback/*").permitAll()
                        // C01 : création de compte en libre-service, limitée en débit (route inscription-limite).
                        .pathMatchers(HttpMethod.POST, "/api/comptes/inscription").permitAll()
                        .pathMatchers("/api/favoris/**").hasRole(ETUDIANT_INSCRIT)
                        // ADMIN : modération, avis signalés, audit et indicateurs (A03, A04) ; chaque service filtre ensuite.
                        .pathMatchers("/api/logements/**").hasAnyRole(ETUDIANT_INSCRIT, BAILLEUR, ADMIN)
                        .pathMatchers("/api/baux/stats").hasRole(ADMIN)
                        .pathMatchers("/api/visites/**", "/api/dossiers/**", "/api/reservations/**", "/api/baux/**")
                                .hasAnyRole(ETUDIANT_INSCRIT, BAILLEUR)
                        .pathMatchers("/api/soldes/collecte/**").hasRole(ADMIN)
                        .pathMatchers("/api/soldes/**", "/api/retraits/**").hasAnyRole(BAILLEUR, ADMIN)
                        .pathMatchers("/api/paiements/**", "/api/quittances/**")
                                .hasAnyRole(ETUDIANT, ETUDIANT_INSCRIT, BAILLEUR)
                        .pathMatchers("/api/incidents/**").hasAnyRole(ETUDIANT, ETUDIANT_INSCRIT, BAILLEUR, ADMIN)
                        .pathMatchers("/api/cite/**").hasAnyRole(ETUDIANT_INSCRIT, GESTIONNAIRE_CITE)
                        .pathMatchers("/api/comptes/**", "/api/notifications/**").authenticated()
                        .anyExchange().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseur())))
                .build();
    }

    static Converter<Jwt, Mono<AbstractAuthenticationToken>> convertisseur() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(SecuriteGatewayConfig::rolesDuRoyaume);
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    /** Rôles du royaume Keycloak (realm_access.roles) → autorités ROLE_xxx, comme KeycloakRolesConverter de commun. */
    static Collection<GrantedAuthority> rolesDuRoyaume(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
