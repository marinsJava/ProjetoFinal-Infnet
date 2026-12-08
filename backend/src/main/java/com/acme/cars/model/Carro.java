package com.acme.cars.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "carro")
@Data@AllArgsConstructor@NoArgsConstructor@Builder
public class Carro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O modelo é obrigatório")
    @Size(max = 60, message = "O modelo deve ter no máximo 60 caracteres")
    private String modelo;

    @Min(value = 1886, message = "O ano deve ser 1886 ou posterior")
    @Max(value = 2100, message = "O ano deve ser no máximo 2100")
    private int ano;

    @NotBlank(message = "A cor é obrigatória")
    @Size(max = 60, message = "A cor deve ter no máximo 60 caracteres")
    private String cor;

    @Min(value = 1, message = "A potência deve ser maior que zero")
    @Max(value = 3000, message = "A potência deve ser no máximo 3000 cv")
    private int cavalosDePotencia;

    @NotBlank(message = "O fabricante é obrigatório")
    @Size(max = 60, message = "O fabricante deve ter no máximo 60 caracteres")
    private String fabricante;

    @NotBlank(message = "O país é obrigatório")
    @Size(max = 60, message = "O país deve ter no máximo 60 caracteres")
    private String pais;

}
