package com.acme.cars.controller;

import com.acme.cars.dto.CarroRequest;
import com.acme.cars.exception.RequisicaoInvalidaException;
import com.acme.cars.model.Carro;
import com.acme.cars.payload.CriteriaRequest;
import com.acme.cars.service.CarroService;
import com.acme.cars.service.CsvService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/carros")
@RequiredArgsConstructor
public class CarroController {
    private static final int TAMANHO_MAXIMO_FILTRO = 60;
    private static final int TAMANHO_MAXIMO_PAGINA = 100;

    private final CarroService carroService;
    private final CsvService csvService;

    @GetMapping("/search")
    public List<Carro> search(
            @RequestHeader(value = "modelo", required = false) Optional<String> modelo,
            @RequestHeader(value = "fabricante", required = false) Optional<String> fabricante,
            @RequestHeader(value = "pais", required = false) Optional<String> pais) {
        modelo.ifPresent(CarroController::validarFiltro);
        fabricante.ifPresent(CarroController::validarFiltro);
        pais.ifPresent(CarroController::validarFiltro);
        return carroService.search(new CriteriaRequest(modelo, fabricante, pais));
    }

    @GetMapping
    public ResponseEntity<List<Carro>> listarTodos(@RequestHeader(value = "page", defaultValue = "0") int page,
                                                   @RequestHeader(value = "size", defaultValue = "10") int size) {
        if (page < 0 || size < 1 || size > TAMANHO_MAXIMO_PAGINA) {
            throw new RequisicaoInvalidaException(
                    "page deve ser 0 ou maior e size deve estar entre 1 e " + TAMANHO_MAXIMO_PAGINA + ".");
        }
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(carroService.count()))
                .body(carroService.getAllPaginado(page, size));
    }

    @GetMapping("/{id}")
    public Carro buscarPorId(@PathVariable Long id) {
        return carroService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Carro> criar(@Valid @RequestBody CarroRequest request) {
        Carro criado = carroService.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public Carro atualizar(@PathVariable Long id, @Valid @RequestBody CarroRequest request) {
        return carroService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        carroService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export-cars")
    public ResponseEntity<byte[]> exportar() {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("carros.csv").build().toString())
                .body(csvService.gerar());
    }

    private static void validarFiltro(String valor) {
        if (valor.length() > TAMANHO_MAXIMO_FILTRO) {
            throw new RequisicaoInvalidaException(
                    "Cada filtro deve ter no máximo " + TAMANHO_MAXIMO_FILTRO + " caracteres.");
        }
    }
}
