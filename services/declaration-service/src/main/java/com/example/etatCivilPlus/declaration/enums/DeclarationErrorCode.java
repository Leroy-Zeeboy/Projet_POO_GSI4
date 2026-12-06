package com.example.etatCivilPlus.declaration.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum DeclarationErrorCode implements ApiErrorCode {
    NOT_FOUND("DECLARATION_NOT_FOUND", "Déclaration introuvable : %s", HttpStatus.NOT_FOUND),
    NUMBER_ALREADY_EXISTS("DECLARATION_NUMBER_ALREADY_EXISTS", "Ce numéro de déclaration existe déjà", HttpStatus.BAD_REQUEST),
    TYPE_INACTIVE("DECLARATION_TYPE_INACTIVE", "Le type de déclaration n'est pas actif dans le référentiel", HttpStatus.BAD_REQUEST),
    REJECTION_REASON_REQUIRED("DECLARATION_REJECTION_REASON_REQUIRED", "Le motif de rejet est obligatoire", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus status;

    DeclarationErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String code() { return code; }
    @Override public String messageTemplate() { return message; }
    @Override public HttpStatus status() { return status; }
}
