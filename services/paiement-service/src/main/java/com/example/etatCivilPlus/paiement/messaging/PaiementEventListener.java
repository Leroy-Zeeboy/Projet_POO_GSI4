package com.example.etatCivilPlus.paiement.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.paiement.model.DemandeCopie;
import com.example.etatCivilPlus.paiement.repository.DemandeCopieRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaiementEventListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final DemandeCopieRepository demandeCopieRepository;

    public PaiementEventListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                 DemandeCopieRepository demandeCopieRepository) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.demandeCopieRepository = demandeCopieRepository;
    }

    @KafkaListener(topics = "${messaging.kafka.events-topic:etatcivil.business-events.v1}")
    @Transactional
    public void consume(String json) {
        BusinessEvent event;
        try {
            event = objectMapper.readValue(json, BusinessEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid business event JSON", exception);
        }
        event.requireSupportedVersion(1);
        if (!EventTypes.DOCUMENT_GENERE.equals(event.eventType())) {
            return;
        }
        Object demandeIdValue = event.payload().get("demandeId");
        if (demandeIdValue == null) {
            return;
        }
        if (!eventInbox.claim("paiement-service", event)) {
            return;
        }
        Long demandeId = Long.valueOf(demandeIdValue.toString());
        DemandeCopie demande = demandeCopieRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException(
                        "No payment request found for generated document event: " + demandeId));
        demande.setStatut("DOCUMENT_GENERE");
        demandeCopieRepository.save(demande);
    }
}
