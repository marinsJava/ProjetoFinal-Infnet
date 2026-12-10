package com.acme.cars.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {
    private final ConcurrentHashMap<String, Instant> revogados = new ConcurrentHashMap<>();

    public void revogar(String jti, Instant expiraEm) {
        limparExpirados();
        if (jti != null && expiraEm != null) revogados.put(jti, expiraEm);
    }

    public boolean estaRevogado(String jti) {
        return jti != null && revogados.containsKey(jti);
    }

    private void limparExpirados() {
        Instant agora = Instant.now();
        revogados.values().removeIf(expiraEm -> expiraEm.isBefore(agora));
    }
}
