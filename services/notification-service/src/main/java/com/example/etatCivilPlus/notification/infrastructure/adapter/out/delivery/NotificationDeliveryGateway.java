package com.example.etatCivilPlus.notification.infrastructure.adapter.out.delivery;

import com.example.etatCivilPlus.notification.application.port.out.NotificationDeliveryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class NotificationDeliveryGateway implements NotificationDeliveryPort {
    private final JavaMailSender mailSender;
    private final RestClient restClient;
    private final String smsGatewayUrl;
    private final String smsGatewayToken;
    private final String mailFrom;

    public NotificationDeliveryGateway(
            JavaMailSender mailSender,
            @Value("${notification.sms.gateway-url:}") String smsGatewayUrl,
            @Value("${notification.sms.gateway-token:}") String smsGatewayToken,
            @Value("${notification.email.from:no-reply@etatcivil.local}") String mailFrom) {
        this.mailSender = mailSender;
        this.restClient = RestClient.create();
        this.smsGatewayUrl = smsGatewayUrl;
        this.smsGatewayToken = smsGatewayToken;
        this.mailFrom = mailFrom;
    }

    @Override
    public void sendEmail(String recipient, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(content);
        mailSender.send(message);
    }

    @Override
    public void sendSms(String telephone, String content, String commandId) {
        if (smsGatewayUrl.isBlank()) {
            throw new IllegalStateException("NOTIFICATION_SMS_GATEWAY_URL is not configured");
        }
        Map<String, String> body = new LinkedHashMap<>();
        body.put("to", telephone);
        body.put("message", content);
        body.put("idempotencyKey", commandId);
        var request = restClient.post().uri(smsGatewayUrl).body(body);
        if (!smsGatewayToken.isBlank()) {
            request = request.header("Authorization", "Bearer " + smsGatewayToken);
        }
        request.retrieve().toBodilessEntity();
    }
}
