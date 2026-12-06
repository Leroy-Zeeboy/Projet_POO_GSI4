package com.example.etatCivilPlus.document.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum DocumentErrorCode implements ApiErrorCode {
    NOT_FOUND("DOCUMENT_NOT_FOUND", "Document introuvable : %s", HttpStatus.NOT_FOUND),
    NUMBER_ALREADY_EXISTS("DOCUMENT_NUMBER_ALREADY_EXISTS", "Ce numéro de document existe déjà", HttpStatus.BAD_REQUEST),
    ACT_CITIZEN_MISMATCH("DOCUMENT_ACT_CITIZEN_MISMATCH", "L'acte appartient à un autre citoyen", HttpStatus.CONFLICT),
    ACT_NOT_ACTIVE("DOCUMENT_ACT_NOT_ACTIVE", "Seul un acte signé et actif peut produire une copie", HttpStatus.CONFLICT);

    private final String code;
    private final String message;
    private final HttpStatus status;

    DocumentErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String code() { return code; }
    @Override public String messageTemplate() { return message; }
    @Override public HttpStatus status() { return status; }
}
