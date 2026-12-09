package com.acme.cars.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthUserDTO(
        @NotBlank(message = "O e-mail é obrigatório") @Size(max = 120, message = "E-mail muito longo") String email,
        @NotBlank(message = "A senha é obrigatória") @Size(max = 100, message = "Senha muito longa") String password) {
}
