package com.example.etatCivilPlus.exceptions;

import org.springframework.http.HttpStatus;

public class AppException extends RuntimeException {
    private final ApiErrorCode errorCode;
    private final HttpStatus status;

    public AppException(ApiErrorCode errorCode, Object... arguments) {
        this(errorCode, null, arguments);
    }

    public AppException(ApiErrorCode errorCode, Throwable cause, Object... arguments) {
        super(arguments.length == 0
                ? errorCode.messageTemplate()
                : String.format(errorCode.messageTemplate(), arguments), cause);
        this.errorCode = errorCode;
        this.status = errorCode.status();
    }

    public AppException(String message, HttpStatus status) {
        super(message);
        this.errorCode = null;
        this.status = status;
    }

    public AppException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.status = status;
    }

    public ApiErrorCode getErrorCode() {
        return errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
