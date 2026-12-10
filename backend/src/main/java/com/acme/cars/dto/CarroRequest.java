package com.acme.cars.dto;

import com.acme.cars.model.Carro;
import jakarta.validation.constraints.*;

public record CarroRequest(
        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 60, message = "O modelo deve ter no máximo 60 caracteres") String modelo,

        @NotBlank(message = "O fabricante é obrigatório")
        @Size(max = 60, message = "O fabricante deve ter no máximo 60 caracteres") String fabricante,

        @NotBlank(message = "O país é obrigatório")
        @Size(max = 60, message = "O país deve ter no máximo 60 caracteres") String pais,

        @NotBlank(message = "A cor é obrigatória")
        @Size(max = 60, message = "A cor deve ter no máximo 60 caracteres") String cor,

        @NotNull(message = "O ano é obrigatório")
        @Min(value = 1886, message = "O ano deve ser 1886 ou posterior")
        @Max(value = 2100, message = "O ano deve ser no máximo 2100") Integer ano,

        @NotNull(message = "A potência é obrigatória")
        @Min(value = 1, message = "A potência deve ser maior que zero")
        @Max(value = 3000, message = "A potência deve ser no máximo 3000 cv") Integer cavalosDePotencia,

        Long version) {

    public Carro toEntity() {
        Carro carro = new Carro();
        applyTo(carro);
        return carro;
    }

    public void applyTo(Carro carro) {
        carro.setModelo(modelo.trim());
        carro.setFabricante(fabricante.trim());
        carro.setPais(pais.trim());
        carro.setCor(cor.trim());
        carro.setAno(ano);
        carro.setCavalosDePotencia(cavalosDePotencia);
    }
}
