package fr.logecampus.maintenance.infrastructure.bail;

import org.springframework.context.annotation.Bean;

import feign.RequestInterceptor;

/** Ajoute le jeton du compte de service (ou, à défaut, celui de l'utilisateur) aux appels vers bail-service. */
class ConfigurationJetonService {

    @Bean
    RequestInterceptor jetonServiceInterceptor(FournisseurJetonService fournisseur) {
        return requete -> fournisseur.jeton()
                .ifPresent(jeton -> requete.header("Authorization", "Bearer " + jeton));
    }
}
