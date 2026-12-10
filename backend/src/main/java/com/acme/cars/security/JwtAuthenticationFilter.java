package com.acme.cars.security;

import com.acme.cars.service.TokenBlacklistService;
import com.acme.cars.service.TokenService;
import com.acme.cars.service.UsuarioService;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokenService;
    private final UsuarioService usuarioService;
    private final TokenBlacklistService blacklist;

    public JwtAuthenticationFilter(TokenService tokenService, UsuarioService usuarioService,
                                   TokenBlacklistService blacklist) {
        this.tokenService = tokenService;
        this.usuarioService = usuarioService;
        this.blacklist = blacklist;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            BearerToken.from(request.getHeader(HttpHeaders.AUTHORIZATION)).ifPresent(this::autenticar);
        }
        chain.doFilter(request, response);
    }

    private void autenticar(String token) {
        try {
            DecodedJWT jwt = tokenService.verify(token);
            if (blacklist.estaRevogado(jwt.getId())) return;
            usuarioService.findById(tokenService.getUsuarioId(jwt)).ifPresent(usuario -> {
                var autoridade = new SimpleGrantedAuthority("ROLE_" + usuario.getRole().name());
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(usuario.getEmail(), null, List.of(autoridade)));
            });
        } catch (JWTVerificationException | NumberFormatException ex) {
            SecurityContextHolder.clearContext();
        }
    }
}
