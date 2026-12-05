package com.example.etatCivilPlus.events.rabbit;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.rabbitmq.autoconfigure.RabbitAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.aopalliance.intercept.MethodInterceptor;

@AutoConfiguration
@AutoConfigureBefore(RabbitAutoConfiguration.class)
@ConditionalOnClass({Queue.class, SimpleRabbitListenerContainerFactory.class})
public class RabbitMessagingConfiguration {
    public static final String COMMAND_EXCHANGE = "etatcivil.commands";
    public static final String DEAD_LETTER_EXCHANGE = "etatcivil.commands.dlx";

    @Bean
    DirectExchange commandExchange() {
        return new DirectExchange(COMMAND_EXCHANGE, true, false);
    }

    @Bean
    DirectExchange commandDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue pdfGenerationQueue() {
        return durableQueue("generation.pdf");
    }

    @Bean
    Queue smsNotificationsQueue() {
        return durableQueue("notifications.sms");
    }

    @Bean
    Queue emailNotificationsQueue() {
        return durableQueue("notifications.email");
    }

    @Bean
    Queue pdfGenerationDeadLetterQueue() {
        return QueueBuilder.durable("generation.pdf.dlq").build();
    }

    @Bean
    Queue smsNotificationsDeadLetterQueue() {
        return QueueBuilder.durable("notifications.sms.dlq").build();
    }

    @Bean
    Queue emailNotificationsDeadLetterQueue() {
        return QueueBuilder.durable("notifications.email.dlq").build();
    }

    @Bean
    Binding pdfGenerationBinding(Queue pdfGenerationQueue, DirectExchange commandExchange) {
        return BindingBuilder.bind(pdfGenerationQueue).to(commandExchange).with("generation.pdf");
    }

    @Bean
    Binding smsNotificationsBinding(Queue smsNotificationsQueue, DirectExchange commandExchange) {
        return BindingBuilder.bind(smsNotificationsQueue).to(commandExchange).with("notifications.sms");
    }

    @Bean
    Binding emailNotificationsBinding(Queue emailNotificationsQueue, DirectExchange commandExchange) {
        return BindingBuilder.bind(emailNotificationsQueue).to(commandExchange).with("notifications.email");
    }

    @Bean
    Binding pdfDeadLetterBinding(Queue pdfGenerationDeadLetterQueue, DirectExchange commandDeadLetterExchange) {
        return BindingBuilder.bind(pdfGenerationDeadLetterQueue)
                .to(commandDeadLetterExchange).with("generation.pdf.dlq");
    }

    @Bean
    Binding smsDeadLetterBinding(Queue smsNotificationsDeadLetterQueue, DirectExchange commandDeadLetterExchange) {
        return BindingBuilder.bind(smsNotificationsDeadLetterQueue)
                .to(commandDeadLetterExchange).with("notifications.sms.dlq");
    }

    @Bean
    Binding emailDeadLetterBinding(Queue emailNotificationsDeadLetterQueue, DirectExchange commandDeadLetterExchange) {
        return BindingBuilder.bind(emailNotificationsDeadLetterQueue)
                .to(commandDeadLetterExchange).with("notifications.email.dlq");
    }

    @Bean
    @ConditionalOnMissingBean(name = "rabbitListenerContainerFactory")
    SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MethodInterceptor listenerRetryInterceptor) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setDefaultRequeueRejected(false);
        factory.setAdviceChain(listenerRetryInterceptor);
        return factory;
    }

    @Bean
    @ConditionalOnMissingBean
    MethodInterceptor listenerRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .maxRetries(2)
                .backOffOptions(1000, 2.0, 10000)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    private Queue durableQueue(String name) {
        return QueueBuilder.durable(name)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(name + ".dlq")
                .build();
    }
}
