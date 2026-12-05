package com.example.etatCivilPlus.clients;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

public final class InterserviceCalls {
    private InterserviceCalls() {}

    public static <T> T call(String serviceName, Supplier<T> request) {
        try {
            return request.get();
        } catch (FeignException exception) {
            HttpStatus status = switch (exception.status()) {
                case 400, 422 -> HttpStatus.BAD_REQUEST;
                case 404 -> HttpStatus.NOT_FOUND;
                default -> HttpStatus.SERVICE_UNAVAILABLE;
            };
            throw new ResponseStatusException(status,
                    "The " + serviceName + " service could not complete the request", exception);
        }
    }
}
