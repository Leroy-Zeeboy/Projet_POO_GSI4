package cm.voyagecam.trajet.infrastructure.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {
    public static final String QUEUE_EXPIRATION_DELAY = "siege.expiration.delay";
    public static final String QUEUE_EXPIRATION = "siege.expiration";

    @Bean
    public Queue siegeExpirationDelayQueue() {
        return QueueBuilder.durable(QUEUE_EXPIRATION_DELAY)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", QUEUE_EXPIRATION)
                .withArgument("x-message-ttl", 600_000)
                .build();
    }

    @Bean
    public Queue siegeExpirationQueue() {
        return QueueBuilder.durable(QUEUE_EXPIRATION).build();
    }
}
