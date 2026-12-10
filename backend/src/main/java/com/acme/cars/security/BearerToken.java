package com.acme.cars.security;

import java.util.Optional;

public final class BearerToken {
    private static final String PREFIXO = "Bearer ";

    private BearerToken() {}

    public static Optional<String> from(String cabecalho) {
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO)) return Optional.empty();
        String token = cabecalho.substring(PREFIXO.length()).trim();
        return token.isEmpty() ? Optional.empty() : Optional.of(token);
    }
}
