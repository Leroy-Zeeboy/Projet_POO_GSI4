package com.example.etatCivilPlus.notification.application.port.in;

public interface DeliverNotification {
    void livrer(NotificationDeliveryRequest command);
}
