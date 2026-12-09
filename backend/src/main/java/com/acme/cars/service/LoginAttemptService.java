package com.acme.cars.service;

import com.acme.cars.exception.TooManyAttemptsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private record Tentativas(int falhas, Instant inicio) {}

    private static final int LIMITE_DE_CHAVES = 10_000;

    private final ConcurrentHashMap<String, Tentativas> tentativas = new ConcurrentHashMap<>();
    private final int maxFalhas;
    private final Duration janela;

    public LoginAttemptService(
            @Value("${app.security.login.max-attempts:5}") int maxFalhas,
            @Value("${app.security.login.lock-seconds:60}") long janelaSegundos) {
        this.maxFalhas = maxFalhas;
        this.janela = Duration.ofSeconds(janelaSegundos);
    }

    public static String chave(String ip, String email) {
        return ip + "|" + (email == null ? "" : email.trim().toLowerCase());
    }

    public void verificar(String chave) {
        Tentativas t = tentativas.get(chave);
        if (t == null) return;
        Instant fim = t.inicio().plus(janela);
        if (Instant.now().isAfter(fim)) {
            tentativas.remove(chave);
        } else if (t.falhas() >= maxFalhas) {
            throw new TooManyAttemptsException(Math.max(1, Duration.between(Instant.now(), fim).toSeconds()));
        }
    }

    public void registrarFalha(String chave) {
        if (tentativas.size() > LIMITE_DE_CHAVES) tentativas.clear(); // evita crescimento sem limite
        tentativas.merge(chave, new Tentativas(1, Instant.now()),
                (atual, novo) -> Instant.now().isAfter(atual.inicio().plus(janela))
                        ? novo
                        : new Tentativas(atual.falhas() + 1, atual.inicio()));
    }

    public void registrarSucesso(String chave) {
        tentativas.remove(chave);
    }
}
