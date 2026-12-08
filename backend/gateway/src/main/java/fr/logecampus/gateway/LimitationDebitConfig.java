package fr.logecampus.gateway;

import java.util.Optional;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;

import reactor.core.publisher.Mono;

/**
 * Limitation de débit (Redis) sur OTP, paiements et retraits (architecture.md, 3.1) :
 * la clé est l'utilisateur du jeton, à défaut l'adresse IP.
 */
@Configuration
public class LimitationDebitConfig {

    @Bean
    KeyResolver cleUtilisateurOuIp() {
        return echange -> ReactiveSecurityContextHolder.getContext()
                .mapNotNull(contexte -> contexte.getAuthentication())
                .map(auth -> "u:" + auth.getName())
                .switchIfEmpty(Mono.fromSupplier(() -> "ip:" + Optional.ofNullable(echange.getRequest().getRemoteAddress())
                        .map(adresse -> adresse.getAddress().getHostAddress())
                        .orElse("inconnue")));
    }
}
