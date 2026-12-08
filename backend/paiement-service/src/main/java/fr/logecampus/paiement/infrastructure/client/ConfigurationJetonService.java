package fr.logecampus.paiement.infrastructure.client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.RequestInterceptor;

/** Ajoute le jeton du compte de service (ou, à défaut, celui de l'utilisateur) aux appels Feign. */
@Configuration
class ConfigurationJetonService {

    @Bean
    RequestInterceptor jetonServiceInterceptor(FournisseurJetonService fournisseur) {
        return requete -> fournisseur.jeton()
                .ifPresent(jeton -> requete.header("Authorization", "Bearer " + jeton));
    }
}
