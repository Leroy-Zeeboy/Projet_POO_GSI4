package com.example.etatCivilPlus.exceptions;

import org.springframework.http.HttpStatus;

public enum CommonErrorCode implements ApiErrorCode {
    INVALID_REQUEST("INVALID_REQUEST", "La requête est invalide.", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "La ressource demandée est introuvable.", HttpStatus.NOT_FOUND),
    RESOURCE_CONFLICT("RESOURCE_CONFLICT", "La requête entre en conflit avec l'état actuel.", HttpStatus.CONFLICT),
    INTERNAL_ERROR("INTERNAL_ERROR", "Une erreur interne est survenue.", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String messageTemplate;
    private final HttpStatus status;

    CommonErrorCode(String code, String messageTemplate, HttpStatus status) {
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
