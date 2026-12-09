package com.acme.cars.dto;

import com.acme.cars.model.Role;
import com.acme.cars.model.Usuario;

public record UsuarioResponseDTO(Long id, String nome, String email, String cargo, String avatar, Role role) {
    public static UsuarioResponseDTO from(Usuario u) {
        return new UsuarioResponseDTO(u.getId(), u.getNome(), u.getEmail(), u.getCargo(), u.getAvatar(), u.getRole());
    }
}
