package com.acme.cars.service;

import com.acme.cars.dto.AuthUserDTO;
import com.acme.cars.exception.AuthenticationException;
import com.acme.cars.model.Usuario;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SecurityService {
    private final UsuarioService usuarioService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final TokenBlacklistService tokenBlacklistService;

    private String hashFalso;

    @PostConstruct
    void iniciar() {
        hashFalso = passwordEncoder.encode("senha-que-nunca-sera-usada");
    }

    public String authenticate(AuthUserDTO dto, String ip) {
        String chave = LoginAttemptService.chave(ip, dto.email());
        loginAttemptService.verificar(chave);

        Optional<Usuario> usuario = usuarioService.findByEmail(dto.email().trim());
        String hash = usuario.map(Usuario::getPassword).orElse(hashFalso);
        boolean senhaConfere = passwordEncoder.matches(dto.password(), hash);

        if (usuario.isEmpty() || !senhaConfere) {
            loginAttemptService.registrarFalha(chave);
            throw new AuthenticationException("Usuário ou senha inválidos");
        }
        loginAttemptService.registrarSucesso(chave);
        return tokenService.generateToken(usuario.get());
    }

    public void logout(String token) {
        DecodedJWT jwt = tokenService.verify(token);
        tokenBlacklistService.revogar(jwt.getId(), jwt.getExpiresAtAsInstant());
    }
}
