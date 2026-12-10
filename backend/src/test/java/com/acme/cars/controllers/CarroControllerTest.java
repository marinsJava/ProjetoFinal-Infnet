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

    private record Criado(long id, long version) {}

    @Autowired
    private MockMvc mockMvc;

    private static String corpo(String modelo) {
        return """
                {"modelo":"%s","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120}""".formatted(modelo);
    }

    private static String corpo(String modelo, long version) {
        return """
                {"modelo":"%s","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120,"version":%d}"""
                .formatted(modelo, version);
    }

    private Criado criarCarro(String modelo) throws Exception {
        String resposta = mockMvc.perform(post("/api/carros")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo(modelo)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return new Criado(((Number) JsonPath.read(resposta, "$.id")).longValue(),
                ((Number) JsonPath.read(resposta, "$.version")).longValue());
    }

    @Test
    @DisplayName("POST sem ano ou potência devolve 400 (não assume 0)")
    void criacaoSemNumerosDevolve400() throws Exception {
        mockMvc.perform(post("/api/carros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"modelo\":\"X\",\"fabricante\":\"A\",\"pais\":\"B\",\"cor\":\"C\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ano").exists())
                .andExpect(jsonPath("$.errors.cavalosDePotencia").exists());
    }

    @Test
    @DisplayName("POST ignora id e version enviados pelo cliente (mass assignment)")
    void criacaoIgnoraIdEVersionDoCorpo() throws Exception {
        String corpoMalicioso = """
                {"id":777777,"version":42,"modelo":"Forjado","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120}""";
        mockMvc.perform(post("/api/carros").contentType(MediaType.APPLICATION_JSON).content(corpoMalicioso))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(777777)))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    @DisplayName("POST apara espaços dos textos")
    void criacaoApagaEspacos() throws Exception {
        mockMvc.perform(post("/api/carros").contentType(MediaType.APPLICATION_JSON).content(corpo("  Aparado  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modelo").value("Aparado"));
    }

    @Test
    @DisplayName("GET com id que não é número devolve 400 em JSON")
    void idInvalidoDevolve400() throws Exception {
        mockMvc.perform(get("/api/carros/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Paginação inválida (page negativo, size 0 ou texto) devolve 400")
    void paginacaoInvalidaDevolve400() throws Exception {
        mockMvc.perform(get("/api/carros").header("page", "-1")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/carros").header("size", "0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/carros").header("page", "abc")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Busca trata % como texto, não como curinga")
    void buscaNaoInterpretaCuringas() throws Exception {
        mockMvc.perform(get("/api/carros/search").header("modelo", "%"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("Filtro de busca com mais de 60 caracteres devolve 400")
    void filtroGrandeDemaisDevolve400() throws Exception {
        mockMvc.perform(get("/api/carros/search").header("modelo", "a".repeat(61)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT atualiza os dados, incrementa a versão e o GET devolve o valor novo")
    void atualizaCarroExistente() throws Exception {
        Criado criado = criarCarro("Antes");

        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Depois", criado.version())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(criado.id()))
                .andExpect(jsonPath("$.modelo").value("Depois"))
                .andExpect(jsonPath("$.version").value(criado.version() + 1));

        mockMvc.perform(get("/api/carros/{id}", criado.id()))
                .andExpect(jsonPath("$.modelo").value("Depois"));
    }

    @Test
    @DisplayName("PUT com versão desatualizada devolve 409 e não sobrescreve a alteração de outra pessoa")
    void versaoDesatualizadaDevolve409() throws Exception {
        Criado criado = criarCarro("Original");

        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("DaPessoaA", criado.version())))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("DaPessoaB", criado.version())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(get("/api/carros/{id}", criado.id()))
                .andExpect(jsonPath("$.modelo").value("DaPessoaA"));
    }

    @Test
    @DisplayName("PUT sem version devolve 400")
    void atualizacaoSemVersionDevolve400() throws Exception {
        Criado criado = criarCarro("SemVersion");
        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Qualquer")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT ignora um id diferente enviado no corpo")
    void idDoCaminhoPrevaleceSobreIdDoCorpo() throws Exception {
        Criado criado = criarCarro("Original");
        String corpoComIdFalso = """
                {"id":999999,"modelo":"Alterado","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120,"version":%d}"""
                .formatted(criado.version());

        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(corpoComIdFalso))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(criado.id()));

        mockMvc.perform(get("/api/carros/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT com dados inválidos devolve 400 com erros por campo e não altera o registro")
    void atualizacaoInvalidaDevolve400() throws Exception {
        Criado criado = criarCarro("Intacto");
        String invalido = """
                {"modelo":"","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":1700,"cavalosDePotencia":0,"version":%d}"""
                .formatted(criado.version());

        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.modelo").exists())
                .andExpect(jsonPath("$.errors.ano").exists())
                .andExpect(jsonPath("$.errors.cavalosDePotencia").exists());

        mockMvc.perform(get("/api/carros/{id}", criado.id()))
                .andExpect(jsonPath("$.modelo").value("Intacto"));
    }

    @Test
    @DisplayName("PUT em id inexistente devolve 404 com mensagem em JSON")
    void atualizarInexistenteDevolve404() throws Exception {
        mockMvc.perform(put("/api/carros/{id}", 987654)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Fantasma", 0)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Carro não encontrado com id: 987654"));
    }

    @Test
    @DisplayName("DELETE devolve 204 e o carro deixa de existir")
    void excluiCarroExistente() throws Exception {
        Criado criado = criarCarro("Descartavel");
        mockMvc.perform(delete("/api/carros/{id}", criado.id())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/carros/{id}", criado.id())).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE repetido devolve 404 na segunda chamada")
    void excluirDuasVezesDevolve404() throws Exception {
        Criado criado = criarCarro("UmaVezSo");
        mockMvc.perform(delete("/api/carros/{id}", criado.id())).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/carros/{id}", criado.id()))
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
        Criado removido = criarCarro("Sai");
        Criado mantido = criarCarro("Fica");

        mockMvc.perform(delete("/api/carros/{id}", removido.id())).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/carros/{id}", mantido.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("Fica"));
    }

    @Test
    @DisplayName("Ciclo completo: criar, ler, atualizar e excluir")
    void cicloCompleto() throws Exception {
        Criado criado = criarCarro("Ciclo");
        mockMvc.perform(get("/api/carros/{id}", criado.id())).andExpect(status().isOk());
        mockMvc.perform(put("/api/carros/{id}", criado.id())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Ciclo2", criado.version())))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/carros/{id}", criado.id())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/carros/{id}", criado.id())).andExpect(status().isNotFound());
    }
}
