package com.example.etatCivilPlus.notification.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum NotificationErrorCode implements ApiErrorCode {
    NOT_FOUND("NOTIFICATION_NOT_FOUND", "Notification introuvable : %s", HttpStatus.NOT_FOUND);

    private final String code;
    private final String message;
    private final HttpStatus status;

    NotificationErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String code() { return code; }
    @Override public String messageTemplate() { return message; }
    @Override public HttpStatus status() { return status; }
}
