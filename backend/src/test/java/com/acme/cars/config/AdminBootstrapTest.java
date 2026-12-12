package com.acme.cars.config;

import com.acme.cars.model.Role;
import com.acme.cars.model.Usuario;
import com.acme.cars.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class   AdminBootstrapTest {

    private final UsuarioRepository repo = mock(UsuarioRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private AdminBootstrap bootstrap(String email, String senha) {
        return new AdminBootstrap(repo, encoder, email, senha, "Admin");
    }

    @Test
    @DisplayName("Banco vazio: cria o ADMIN com a senha em BCrypt")
    void criaAdminQuandoBancoVazio() {
        when(repo.count()).thenReturn(0L);

        bootstrap("admin@empresa.com", "uma-senha-bem-grande-123").run(null);

        ArgumentCaptor<Usuario> capturado = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(capturado.capture());
        Usuario salvo = capturado.getValue();
        assertEquals("admin@empresa.com", salvo.getEmail());
        assertEquals(Role.ADMIN, salvo.getRole());
        assertNotEquals("uma-senha-bem-grande-123", salvo.getPassword());
        assertTrue(encoder.matches("uma-senha-bem-grande-123", salvo.getPassword()));
    }

    @Test
    @DisplayName("Já existem usuários: não cria nada")
    void naoCriaSeJaHaUsuarios() {
        when(repo.count()).thenReturn(3L);
        bootstrap("admin@empresa.com", "uma-senha-bem-grande-123").run(null);
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("Sem e-mail ou senha configurados: não faz nada")
    void naoFazNadaSemConfiguracao() {
        bootstrap("", "").run(null);
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("Senha curta é recusada: a aplicação não sobe com administrador fraco")
    void recusaSenhaCurta() {
        when(repo.count()).thenReturn(0L);
        assertThrows(IllegalStateException.class, () -> bootstrap("admin@empresa.com", "curta").run(null));
        verify(repo, never()).save(any());
    }
}
