package fr.logecampus.notification.infrastructure.rabbit;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * File « notifications.envoi » (architecture.md, 2.3) : 3 tentatives (spring.rabbitmq.listener.simple.retry),
 * puis le message est rejeté vers l'échange d'erreurs et rangé dans « notifications.envoi.erreurs » (DLQ).
 */
@Configuration
public class ConfigurationRabbit {

    public static final String ECHANGE = "notifications";
    public static final String FILE_ENVOI = "notifications.envoi";
    public static final String ECHANGE_ERREURS = "notifications.erreurs";
    public static final String FILE_ERREURS = "notifications.envoi.erreurs";

    @Bean
    DirectExchange echangeNotifications() {
        return new DirectExchange(ECHANGE, true, false);
    }

    @Bean
    DirectExchange echangeErreurs() {
        return new DirectExchange(ECHANGE_ERREURS, true, false);
    }

    @Bean
    Queue fileEnvoi() {
        return QueueBuilder.durable(FILE_ENVOI)
                .deadLetterExchange(ECHANGE_ERREURS)
                .deadLetterRoutingKey(FILE_ERREURS)
                .build();
    }

    @Bean
    Queue fileErreurs() {
        return QueueBuilder.durable(FILE_ERREURS).build();
    }

    @Bean
    Binding liaisonEnvoi() {
        return BindingBuilder.bind(fileEnvoi()).to(echangeNotifications()).with(FILE_ENVOI);
    }

    @Bean
    Binding liaisonErreurs() {
        return BindingBuilder.bind(fileErreurs()).to(echangeErreurs()).with(FILE_ERREURS);
    }

    @Bean
    MessageConverter convertisseurJson(ObjectMapper json) {
        Jackson2JsonMessageConverter convertisseur = new Jackson2JsonMessageConverter(json);
        DefaultJackson2JavaTypeMapper types = new DefaultJackson2JavaTypeMapper();
        types.setTrustedPackages("fr.logecampus.notification.domaine");
        convertisseur.setJavaTypeMapper(types);
        return convertisseur;
    }
}
