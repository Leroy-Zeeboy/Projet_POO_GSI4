package com.example.etatCivilPlus.referentiel.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum ReferentielErrorCode implements ApiErrorCode {
    NOT_FOUND("REFERENTIEL_NOT_FOUND", "Référentiel introuvable : %s", HttpStatus.NOT_FOUND),
    CODE_ALREADY_EXISTS("REFERENTIEL_CODE_ALREADY_EXISTS", "Ce code de référentiel existe déjà", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ReferentielErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String code() { return code; }
    @Override public String messageTemplate() { return message; }
    @Override public HttpStatus status() { return status; }
}
