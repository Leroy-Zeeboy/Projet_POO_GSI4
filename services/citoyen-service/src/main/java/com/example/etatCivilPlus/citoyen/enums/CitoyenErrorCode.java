package com.example.etatCivilPlus.citoyen.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum CitoyenErrorCode implements ApiErrorCode {
    CITOYEN_NOT_FOUND("CITOYEN_NOT_FOUND", "Citoyen non trouvé avec l'id : %s", HttpStatus.NOT_FOUND),
    EMAIL_ALREADY_USED("EMAIL_ALREADY_USED", "Un citoyen avec cet email existe déjà", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String messageTemplate;
    private final HttpStatus status;

    CitoyenErrorCode(String code, String messageTemplate, HttpStatus status) {
        this.code = code;
        this.messageTemplate = messageTemplate;
        this.status = status;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String messageTemplate() {
        return messageTemplate;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
