package com.example.etatCivilPlus.events.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final JdbcTemplate jdbcTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectProvider<RabbitTemplate> rabbitTemplateProvider;
    private final String rabbitExchange;

    public OutboxPublisher(
            JdbcTemplate jdbcTemplate,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectProvider<RabbitTemplate> rabbitTemplateProvider,
            @Value("${messaging.rabbit.exchange:etatcivil.commands}") String rabbitExchange
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.rabbitTemplateProvider = rabbitTemplateProvider;
        this.rabbitExchange = rabbitExchange;
    }

    @Scheduled(fixedDelayString = "${messaging.outbox.poll-interval:1000}")
    @Transactional
    public void publishDueMessages() {
        List<OutboxMessage> messages = jdbcTemplate.query("""
                SELECT id, transport, destination, message_key, body, attempts
                FROM event_outbox
                WHERE published_at IS NULL AND available_at <= CURRENT_TIMESTAMP
                ORDER BY created_at
                LIMIT 50
                FOR UPDATE SKIP LOCKED
                """, (rs, rowNum) -> new OutboxMessage(
                rs.getObject("id", java.util.UUID.class),
                rs.getString("transport"),
                rs.getString("destination"),
                rs.getString("message_key"),
                rs.getString("body"),
                rs.getInt("attempts")
        ));

        for (OutboxMessage message : messages) {
            try {
                publish(message);
                jdbcTemplate.update(
                        "UPDATE event_outbox SET published_at = CURRENT_TIMESTAMP, last_error = NULL WHERE id = ?",
                        message.id());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                scheduleRetry(message, exception);
                return;
            } catch (ExecutionException | TimeoutException | AmqpException | IllegalStateException exception) {
                scheduleRetry(message, exception);
            }
        }
    }

    private void publish(OutboxMessage message)
            throws InterruptedException, ExecutionException, TimeoutException {
        if ("KAFKA".equals(message.transport())) {
            kafkaTemplate.send(message.destination(), message.key(), message.body())
                    .get(10, TimeUnit.SECONDS);
            return;
        }
        if ("RABBIT".equals(message.transport())) {
            RabbitTemplate rabbitTemplate = rabbitTemplateProvider.getIfAvailable();
            if (rabbitTemplate == null) {
                throw new IllegalStateException("RabbitTemplate is not configured");
            }
            CorrelationData correlation = new CorrelationData(message.key());
            rabbitTemplate.convertAndSend(rabbitExchange, message.destination(), message.body(), outbound -> {
                outbound.getMessageProperties().setMessageId(message.key());
                outbound.getMessageProperties().setDeliveryMode(
                        org.springframework.amqp.core.MessageDeliveryMode.PERSISTENT);
                return outbound;
            }, correlation);
            CorrelationData.Confirm confirm = correlation.getFuture().get(10, TimeUnit.SECONDS);
            if (!confirm.ack()) {
                throw new IllegalStateException("RabbitMQ rejected message: " + confirm.reason());
            }
            if (correlation.getReturned() != null) {
                throw new IllegalStateException("RabbitMQ could not route message to its queue");
            }
            return;
        }
        throw new IllegalStateException("Unsupported outbox transport: " + message.transport());
    }

    private void scheduleRetry(OutboxMessage message, Exception failure) {
        int nextAttempt = message.attempts() + 1;
        long backoffSeconds = Math.min(300, 1L << Math.min(nextAttempt, 8));
        OffsetDateTime nextAttemptAt = OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(backoffSeconds);
        String error = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
        if (error.length() > 1000) {
            error = error.substring(0, 1000);
        }
        jdbcTemplate.update("""
                UPDATE event_outbox
                SET attempts = ?, available_at = ?, last_error = ?
                WHERE id = ?
                """, nextAttempt, nextAttemptAt, error, message.id());
        log.warn("Outbox publication failed; retry {} scheduled for {}", nextAttempt, message.id(), failure);
    }
}
