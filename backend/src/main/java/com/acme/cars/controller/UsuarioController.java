package com.acme.cars.controller;

import com.acme.cars.dto.AuthUserDTO;
import com.acme.cars.dto.UsuarioResponseDTO;
import com.acme.cars.exception.AuthenticationException;
import com.acme.cars.exception.TooManyAttemptsException;
import com.acme.cars.payload.AuthPayload;
import com.acme.cars.service.SecurityService;
import com.acme.cars.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final SecurityService securityService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> getAllUsuario() {
        return ResponseEntity.ok(usuarioService.findAll().stream().map(UsuarioResponseDTO::from).toList());
    }

    @PostMapping("/login")
    public ResponseEntity<?> autenticate(@Valid @RequestBody AuthUserDTO authUserDTO, HttpServletRequest request) {
        try {
            String token = securityService.authenticate(authUserDTO, request.getRemoteAddr());
            return ResponseEntity.ok(new AuthPayload(token));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "message", ex.getMessage()));
        } catch (TooManyAttemptsException ex) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()))
                    .body(Map.of("status", 429, "message", ex.getMessage()));
        }
    }

    @GetMapping("/my-profile")
    public ResponseEntity<UsuarioResponseDTO> getMyProfile(Authentication authentication) {
        return usuarioService.findByEmail(authentication.getName())
                .map(UsuarioResponseDTO::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
