package com.example.etatCivilPlus.exceptions;

import org.springframework.http.HttpStatus;

public interface ApiErrorCode {
    String code();

    String messageTemplate();

    HttpStatus status();
}
