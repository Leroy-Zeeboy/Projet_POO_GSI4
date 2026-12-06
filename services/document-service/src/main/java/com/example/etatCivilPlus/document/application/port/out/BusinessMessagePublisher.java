package com.example.etatCivilPlus.document.application.port.out;

import java.util.Map;

public interface BusinessMessagePublisher {
    void publishEvent(String producer, String eventType, Map<String, Object> payload);
    void publishCommand(String producer, String commandType, String queue, Map<String, Object> payload);
}
