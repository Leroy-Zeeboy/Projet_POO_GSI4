package com.example.etatCivilPlus.notification.application.port.in;

import java.util.Map;
import java.util.UUID;

public record NotificationDeliveryRequest(UUID commandId, String commandType, Map<String, Object> payload) {}
