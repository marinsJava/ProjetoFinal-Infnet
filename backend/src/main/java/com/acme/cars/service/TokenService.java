package com.acme.cars.service;

import com.acme.cars.model.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenService {
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private static final String ISSUER = "ACME.COM";
    private static final String SEGREDO_DE_DESENVOLVIMENTO_PREFIXO = "dev-only-";

    private final String secret;
    private final Duration expiracao;
    private Algorithm algorithm;
    private JWTVerifier verifier;

    public TokenService(
            @Value("${app.security.jwt.secret}") String secret,
            @Value("${app.security.jwt.expiration-minutes:120}") long expiracaoMinutos) {
        this.secret = secret;
        this.expiracao = Duration.ofMinutes(expiracaoMinutos);
    }

    @PostConstruct
    void iniciar() {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("app.security.jwt.secret precisa ter pelo menos 32 caracteres (defina JWT_SECRET).");
        }
        if (secret.startsWith(SEGREDO_DE_DESENVOLVIMENTO_PREFIXO)) {
            log.warn("Usando o segredo JWT de DESENVOLVIMENTO. Em produção defina a variável de ambiente JWT_SECRET.");
        }
        this.algorithm = Algorithm.HMAC512(secret);
        this.verifier = JWT.require(algorithm).withIssuer(ISSUER).build();
    }

    public String generateToken(Usuario usuario) {
        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(usuario.getId().toString())
                .withJWTId(UUID.randomUUID().toString())
                .withIssuedAt(agora)
                .withExpiresAt(Date.from(agora.plus(expiracao)))
                .withClaim("email", usuario.getEmail())
                .withClaim("role", usuario.getRole().name())
                .sign(algorithm);
    }

    public DecodedJWT verify(String token) throws JWTVerificationException {
        return verifier.verify(token);
    }

    public Long getUsuarioId(DecodedJWT decodedJWT) {
        return Long.valueOf(decodedJWT.getSubject());
    }
}
