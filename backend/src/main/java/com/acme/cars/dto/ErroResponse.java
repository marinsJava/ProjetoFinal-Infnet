package com.acme.cars.dto;

import java.time.Instant;
import java.util.Map;

public record ErroResponse(int status, String message, Map<String, String> errors, String timestamp) {

    public static ErroResponse of(int status, String message) {
        return new ErroResponse(status, message, Map.of(), Instant.now().toString());
    }

    public static ErroResponse of(int status, String message, Map<String, String> errors) {
        return new ErroResponse(status, message, errors, Instant.now().toString());
    }
}
