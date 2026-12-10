package com.acme.cars.config;

import com.acme.cars.model.Role;
import com.acme.cars.model.Usuario;
import com.acme.cars.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    static final int TAMANHO_MINIMO_SENHA = 12;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;
    private final String nome;

    public AdminBootstrap(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          @Value("${app.bootstrap.admin.email:}") String email,
                          @Value("${app.bootstrap.admin.password:}") String senha,
                          @Value("${app.bootstrap.admin.name:Administrador}") String nome) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
        this.nome = nome;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || senha.isBlank()) return;
        if (usuarioRepository.count() > 0) {
            log.info("Já existem usuários: o administrador inicial não foi criado.");
            return;
        }
        if (senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD precisa ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        usuarioRepository.save(Usuario.builder()
                .email(email.trim())
                .nome(nome)
                .cargo("Administrador")
                .password(passwordEncoder.encode(senha))
                .role(Role.ADMIN)
                .build());
        log.info("Administrador inicial criado: {}", email.trim());
    }
}
