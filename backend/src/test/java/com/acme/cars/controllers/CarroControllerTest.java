package com.acme.cars.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CarroControllerTest {

    private static final String CARRO_VALIDO = """
            {"modelo":"%s","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120}""";

    @Autowired
    private MockMvc mockMvc;

    private long criarCarro(String modelo) throws Exception {
        String resposta = mockMvc.perform(post("/api/carros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CARRO_VALIDO.formatted(modelo)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    @Test
    @DisplayName("PUT atualiza os dados e GET devolve o valor novo")
    void atualizaCarroExistente() throws Exception {
        long id = criarCarro("Antes");

        mockMvc.perform(put("/api/carros/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CARRO_VALIDO.formatted("Depois")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.modelo").value("Depois"));

        mockMvc.perform(get("/api/carros/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("Depois"));
    }

    @Test
    @DisplayName("PUT ignora um id diferente enviado no corpo")
    void idDoCaminhoPrevaleceSobreIdDoCorpo() throws Exception {
        long id = criarCarro("Original");
        String corpo = """
                {"id":999999,"modelo":"Alterado","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120}""";

        mockMvc.perform(put("/api/carros/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(get("/api/carros/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT com dados inválidos devolve 400 com erros por campo e não altera o registro")
    void atualizacaoInvalidaDevolve400() throws Exception {
        long id = criarCarro("Intacto");
        String invalido = """
                {"modelo":"","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":1700,"cavalosDePotencia":0}""";

        mockMvc.perform(put("/api/carros/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.modelo").exists())
                .andExpect(jsonPath("$.errors.ano").exists())
                .andExpect(jsonPath("$.errors.cavalosDePotencia").exists());

        mockMvc.perform(get("/api/carros/{id}", id))
                .andExpect(jsonPath("$.modelo").value("Intacto"));
    }

    @Test
    @DisplayName("PUT em id inexistente devolve 404 com mensagem em JSON")
    void atualizarInexistenteDevolve404() throws Exception {
        mockMvc.perform(put("/api/carros/{id}", 987654)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CARRO_VALIDO.formatted("Fantasma")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Carro não encontrado com id: 987654"));
    }

    @Test
    @DisplayName("DELETE devolve 204 e o carro deixa de existir")
    void excluiCarroExistente() throws Exception {
        long id = criarCarro("Descartavel");

        mockMvc.perform(delete("/api/carros/{id}", id)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/carros/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE repetido devolve 404 na segunda chamada")
    void excluirDuasVezesDevolve404() throws Exception {
        long id = criarCarro("UmaVezSo");

        mockMvc.perform(delete("/api/carros/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/carros/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("DELETE em id inexistente devolve 404")
    void excluirInexistenteDevolve404() throws Exception {
        mockMvc.perform(delete("/api/carros/{id}", 987654)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE remove só o carro indicado")
    void excluirNaoAfetaOutrosCarros() throws Exception {
        long idRemovido = criarCarro("Sai");
        long idMantido = criarCarro("Fica");

        mockMvc.perform(delete("/api/carros/{id}", idRemovido)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/carros/{id}", idMantido))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("Fica"));
    }

    @Test
    @DisplayName("Ciclo completo: criar, ler, atualizar e excluir")
    void cicloCompleto() throws Exception {
        long id = criarCarro("Ciclo");

        mockMvc.perform(get("/api/carros/{id}", id)).andExpect(status().isOk());
        mockMvc.perform(put("/api/carros/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CARRO_VALIDO.formatted("Ciclo2")))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/carros/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/carros/{id}", id)).andExpect(status().isNotFound());
    }
}
