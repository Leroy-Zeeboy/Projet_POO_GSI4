package fr.logecampus.paiement.infrastructure.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.application.ServiceEvenementsRecus;

/** Abonnements Kafka de paiement-service (documentation/evenements.md). */
@Component
public class ConsommateurEvenements {

    private final ObjectMapper json;
    private final ServiceEvenementsRecus service;

    public ConsommateurEvenements(ObjectMapper json, ServiceEvenementsRecus service) {
        this.json = json;
        this.service = service;
    }

    @KafkaListener(topics = {Topics.BAIL_SIGNE, Topics.BAIL_TERMINE, Topics.RESERVATION_ANNULEE})
    public void recevoir(String message) throws JsonProcessingException {
        service.recevoir(json.readTree(message));
    }
}
