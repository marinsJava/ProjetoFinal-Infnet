package com.acme.cars.security;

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
    private static final String PREFIXO = "Bearer ";

    private final TokenService tokenService;
    private final UsuarioService usuarioService;

    public JwtAuthenticationFilter(TokenService tokenService, UsuarioService usuarioService) {
        this.tokenService = tokenService;
        this.usuarioService = usuarioService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecalho = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (cabecalho != null && cabecalho.startsWith(PREFIXO)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                DecodedJWT jwt = tokenService.verify(cabecalho.substring(PREFIXO.length()).trim());
                usuarioService.findById(tokenService.getUsuarioId(jwt)).ifPresent(usuario -> {
                    var autoridade = new SimpleGrantedAuthority("ROLE_" + usuario.getRole().name());
                    var autenticacao = new UsernamePasswordAuthenticationToken(
                            usuario.getEmail(), null, List.of(autoridade));
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            } catch (JWTVerificationException | NumberFormatException ex) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
