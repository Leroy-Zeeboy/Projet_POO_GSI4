package com.example.etatCivilPlus.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.apache.kafka.common.TopicPartition;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.kafka.config.TopicBuilder;

@AutoConfiguration
@ConditionalOnClass(NewTopic.class)
public class EventTopicConfiguration {
    @Bean
    @ConditionalOnMissingBean(name = "etatCivilBusinessEventsTopic")
    NewTopic etatCivilBusinessEventsTopic() {
        return TopicBuilder.name("etatcivil.business-events.v1")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    @ConditionalOnMissingBean(name = "etatCivilBusinessEventsDlq")
    NewTopic etatCivilBusinessEventsDlq() {
        return TopicBuilder.name("etatcivil.business-events.v1.dlq")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    @ConditionalOnBean(KafkaTemplate.class)
    @ConditionalOnMissingBean(CommonErrorHandler.class)
    CommonErrorHandler businessEventErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, exception) -> new TopicPartition(
                        record.topic() + ".dlq", record.partition()));
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));
    }
}
