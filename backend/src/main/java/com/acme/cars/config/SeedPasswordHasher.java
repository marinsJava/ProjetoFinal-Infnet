package com.acme.cars.config;

import com.acme.cars.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SeedPasswordHasher implements SmartInitializingSingleton {
    private static final Logger log = LoggerFactory.getLogger(SeedPasswordHasher.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedPasswordHasher(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void afterSingletonsInstantiated() {
        int convertidos = 0;
        for (var usuario : usuarioRepository.findAll()) {
            String senha = usuario.getPassword();
            if (senha != null && !senha.startsWith("$2")) {
                usuario.setPassword(passwordEncoder.encode(senha));
                usuarioRepository.save(usuario);
                convertidos++;
            }
        }
        log.info("Senhas convertidas para BCrypt: {}", convertidos);
    }
}
