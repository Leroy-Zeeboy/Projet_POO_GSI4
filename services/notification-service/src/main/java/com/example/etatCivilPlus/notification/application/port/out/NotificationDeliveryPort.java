package com.example.etatCivilPlus.notification.application.port.out;

public interface NotificationDeliveryPort {
    void sendEmail(String recipient, String subject, String content);
    void sendSms(String telephone, String content, String idempotencyKey);
}
