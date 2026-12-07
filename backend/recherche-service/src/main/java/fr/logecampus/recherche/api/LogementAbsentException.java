package fr.logecampus.recherche.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Logement inconnu ou absent du catalogue. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class LogementAbsentException extends RuntimeException {
    public LogementAbsentException(String logementId) {
        super("Logement absent du catalogue : " + logementId);
    }
}
