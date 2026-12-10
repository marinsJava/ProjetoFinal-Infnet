package com.acme.cars.controller;

import com.acme.cars.dto.AuthUserDTO;
import com.acme.cars.dto.UsuarioResponseDTO;
import com.acme.cars.payload.AuthPayload;
import com.acme.cars.security.BearerToken;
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

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final SecurityService securityService;

    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.findAll().stream().map(UsuarioResponseDTO::from).toList();
    }

    @PostMapping("/login")
    public AuthPayload login(@Valid @RequestBody AuthUserDTO dto, HttpServletRequest request) {
        return new AuthPayload(securityService.authenticate(dto, request.getRemoteAddr()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        BearerToken.from(authorization).ifPresent(securityService::logout);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my-profile")
    public ResponseEntity<UsuarioResponseDTO> meuPerfil(Authentication authentication) {
        return usuarioService.findByEmail(authentication.getName())
                .map(UsuarioResponseDTO::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
