package com.acme.cars.service;

import com.acme.cars.model.Carro;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CsvService {
    private static final String BOM_UTF8 = "\uFEFF"; // o Excel reconhece os acentos
    private static final String INICIOS_DE_FORMULA = "=+-@\t\r";

    private final CarroService carroService;

    public byte[] gerar() {
        List<Carro> carros = carroService.listarTodos();
        StringWriter saida = new StringWriter();
        saida.write(BOM_UTF8);
        try (CSVWriter writer = new CSVWriter(saida)) {
            writer.writeNext(new String[]{"ID", "MODELO", "ANO", "COR", "HP", "FABRICANTE", "PAIS"});
            for (Carro carro : carros) {
                writer.writeNext(new String[]{
                        String.valueOf(carro.getId()),
                        neutralizar(carro.getModelo()),
                        String.valueOf(carro.getAno()),
                        neutralizar(carro.getCor()),
                        String.valueOf(carro.getCavalosDePotencia()),
                        neutralizar(carro.getFabricante()),
                        neutralizar(carro.getPais())
                });
            }
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao gerar o CSV", e);
        }
        return saida.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static String neutralizar(String valor) {
        if (valor != null && !valor.isEmpty() && INICIOS_DE_FORMULA.indexOf(valor.charAt(0)) >= 0) {
            return "'" + valor;
        }
        return valor;
    }
}
