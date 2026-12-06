package com.example.etatCivilPlus.acte.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum ActeErrorCode implements ApiErrorCode {
    ACTE_NOT_FOUND("ACTE_NOT_FOUND", "Acte non trouvé avec l'id : %s", HttpStatus.NOT_FOUND),
    ACTE_NUMBER_ALREADY_EXISTS("ACTE_NUMBER_ALREADY_EXISTS", "Un acte avec ce numéro existe déjà", HttpStatus.BAD_REQUEST),
    ACTE_IMMUTABLE_FOR_UPDATE("ACTE_IMMUTABLE_FOR_UPDATE", "L'acte est immuable et ne peut pas être modifié", HttpStatus.CONFLICT),
    ACTE_CANNOT_DELETE_IMMUTABLE("ACTE_CANNOT_DELETE_IMMUTABLE", "L'acte immuable ne peut pas être supprimé", HttpStatus.CONFLICT),
    ACTE_ALREADY_SIGNED("ACTE_ALREADY_SIGNED", "L'acte est déjà signé et immuable", HttpStatus.CONFLICT),
    ACTE_NOT_SIGNED("ACTE_NOT_SIGNED", "L'acte doit être signé avant révocation", HttpStatus.CONFLICT),
    ACT_TYPE_INACTIVE("ACT_TYPE_INACTIVE", "Le type d'acte n'est pas actif dans le référentiel", HttpStatus.BAD_REQUEST),
    DECLARATION_ID_INVALID("DECLARATION_ID_INVALID", "declarationId doit être numérique", HttpStatus.BAD_REQUEST),
    DECLARATION_NOT_READY("DECLARATION_NOT_READY", "La déclaration n'est pas prête à être signée", HttpStatus.CONFLICT),
    DECLARATION_CITIZEN_MISMATCH("DECLARATION_CITIZEN_MISMATCH", "La déclaration appartient à un autre citoyen", HttpStatus.CONFLICT);

    private final String code;
    private final String messageTemplate;
    private final HttpStatus status;

    ActeErrorCode(String code, String messageTemplate, HttpStatus status) {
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
