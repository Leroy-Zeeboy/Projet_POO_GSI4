package com.example.etatCivilPlus.events.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@AutoConfiguration
@ConditionalOnClass({JdbcTemplate.class, KafkaTemplate.class, ObjectMapper.class})
@ConditionalOnProperty(name = "messaging.outbox.enabled", havingValue = "true", matchIfMissing = true)
@EnableScheduling
public class EventOutboxAutoConfiguration {
    @Bean
    OutboxWriter outboxWriter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        return new OutboxWriter(jdbcTemplate, objectMapper);
    }
    @Bean
    EventInbox eventInbox(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        return new EventInbox(jdbcTemplate, objectMapper);
    }

    @ConditionalOnSingleCandidate(KafkaTemplate.class)
    @Bean
    OutboxPublisher outboxPublisher(
            JdbcTemplate jdbcTemplate,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectProvider<RabbitTemplate> rabbitTemplateProvider,
            org.springframework.core.env.Environment environment
    ) {
        return new OutboxPublisher(
                jdbcTemplate,
                kafkaTemplate,
                rabbitTemplateProvider,
                environment.getProperty("messaging.rabbit.exchange", "etatcivil.commands")
        );
    }
}
