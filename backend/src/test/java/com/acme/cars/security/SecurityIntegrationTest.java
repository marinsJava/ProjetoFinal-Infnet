package com.acme.cars.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Date;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    private static final String CARRO = """
            {"modelo":"Seguro","fabricante":"ACME","pais":"Brasil","cor":"Azul","ano":2024,"cavalosDePotencia":120}""";

    @Autowired private MockMvc mockMvc;
    @Value("${app.security.jwt.secret}") private String jwtSecret;

    private String login(String email, String senha) throws Exception {
        String corpo = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(corpo, "$.token");
    }

    @Test
    @DisplayName("Sem token, rota protegida devolve 401 em JSON")
    void semTokenDevolve401() throws Exception {
        mockMvc.perform(get("/api/carros"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Login válido devolve token que libera a consulta")
    void loginValidoLiberaAcesso() throws Exception {
        String token = login("roadrunner@acme.com", "SenhaForteAdmin123");
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Senha errada e e-mail inexistente devolvem 401 com a MESMA mensagem")
    void loginInvalidoNaoRevelaQualCampoErrou() throws Exception {
        String senhaErrada = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"daffy@acme.com\",\"password\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String emailInexistente = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ninguem@acme.com\",\"password\":\"qualquer\"}"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertEquals(
                JsonPath.read(senhaErrada, "$.message").toString(),
                JsonPath.read(emailInexistente, "$.message").toString());
    }

    @Test
    @DisplayName("Login com corpo vazio devolve 400")
    void loginVazioDevolve400() throws Exception {
        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("Token adulterado ou inventado devolve 401")
    void tokenInvalidoDevolve401() throws Exception {
        String token = login("elmer@acme.com", "SenhaForteAdmin123");
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, token + "x"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Token assinado com outra chave devolve 401")
    void tokenComOutraChaveDevolve401() throws Exception {
        String falso = JWT.create().withIssuer("ACME.COM").withSubject("1")
                .withExpiresAt(Date.from(Instant.now().plusSeconds(600)))
                .sign(Algorithm.HMAC512("outra-chave-qualquer-que-o-servidor-nao-conhece-0123456789"));
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, "Bearer " + falso))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Token expirado devolve 401")
    void tokenExpiradoDevolve401() throws Exception {
        String expirado = JWT.create().withIssuer("ACME.COM").withSubject("1")
                .withExpiresAt(Date.from(Instant.now().minusSeconds(60)))
                .sign(Algorithm.HMAC512(jwtSecret));
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, "Bearer " + expirado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Depois de 5 falhas seguidas o login é bloqueado (429 com Retry-After)")
    void forcaBrutaEBloqueada() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/usuarios/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"forcabruta@acme.com\",\"password\":\"tentativa" + i + "\"}"))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"forcabruta@acme.com\",\"password\":\"outra\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    @DisplayName("USER consulta, mas não cria nem exclui (403)")
    void userNaoAltera() throws Exception {
        String token = login("roadrunner@acme.com", "SenhaForteAdmin123");
        mockMvc.perform(get("/api/carros/1").header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isOk());
        mockMvc.perform(post("/api/carros").header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON).content(CARRO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mockMvc.perform(delete("/api/carros/1").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN cria carros")
    void adminCria() throws Exception {
        String token = login("wile@acme.com", "SenhaForteAdmin123");
        mockMvc.perform(post("/api/carros").header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON).content(CARRO))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Lista de usuários: ADMIN vê, USER recebe 403")
    void listaDeUsuariosSoParaAdmin() throws Exception {
        mockMvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, login("roadrunner@acme.com", "SenhaForteAdmin123")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, login("wile@acme.com", "SenhaForteAdmin123")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Nenhuma resposta de usuário contém senha ou hash")
    void senhaNuncaApareceNasRespostas() throws Exception {
        String admin = login("wile@acme.com", "SenhaForteAdmin123");
        mockMvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(jsonPath("$[0].password").doesNotExist())
                .andExpect(content().string(not(containsString("$2a$"))))
                .andExpect(content().string(not(containsString("SenhaForteAdmin123"))));
        mockMvc.perform(get("/api/usuarios/my-profile").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("wile@acme.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("my-profile sem token devolve 401")
    void perfilExigeLogin() throws Exception {
        mockMvc.perform(get("/api/usuarios/my-profile")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Respostas trazem cabeçalhos de segurança e proíbem cache")
    void cabecalhosDeSeguranca() throws Exception {
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, login("bugs@acme.com", "SenhaForteAdmin123")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    @Test
    @DisplayName("Rotas não listadas na configuração ficam negadas")
    void rotaDesconhecidaEhNegada() throws Exception {
        mockMvc.perform(get("/h2-console")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Logout revoga o token no servidor: ele deixa de funcionar mesmo antes de expirar")
    void logoutRevogaOToken() throws Exception {
        String token = login("daffy@acme.com", "SenhaForteAdmin123");
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isOk());

        mockMvc.perform(post("/api/usuarios/logout").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isNoContent());

        // O mesmo token (como se alguém tivesse uma cópia) não vale mais.
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/usuarios/my-profile").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/usuarios/logout").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Logout de uma sessão não derruba as outras sessões do mesmo usuário")
    void logoutRevogaSoOTokenUsado() throws Exception {
        String sessaoA = login("elmer@acme.com", "SenhaForteAdmin123");
        String sessaoB = login("elmer@acme.com", "SenhaForteAdmin123");

        mockMvc.perform(post("/api/usuarios/logout").header(HttpHeaders.AUTHORIZATION, sessaoA))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, sessaoA)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/carros").header(HttpHeaders.AUTHORIZATION, sessaoB)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Logout sem token devolve 401")
    void logoutExigeToken() throws Exception {
        mockMvc.perform(post("/api/usuarios/logout")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Exportação CSV: baixa como anexo, em memória, e exige login")
    void exportacaoCsv() throws Exception {
        mockMvc.perform(get("/api/carros/export-cars")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/carros/export-cars").header(HttpHeaders.AUTHORIZATION, login("roadrunner@acme.com", "SenhaForteAdmin123")))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("carros.csv")))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(containsString("MODELO")));
    }

    @Test
    @DisplayName("Rota inexistente em /api, sem token, devolve 401 (nada é revelado)")
    void rotaInexistente() throws Exception {
        mockMvc.perform(get("/api/nada")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CORS: origem do front é aceita; origem desconhecida é recusada")
    void cors() throws Exception {
        mockMvc.perform(options("/api/carros/1")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "DELETE")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));

        mockMvc.perform(options("/api/carros/1")
                        .header(HttpHeaders.ORIGIN, "http://site-malicioso.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "DELETE"))
                .andExpect(status().isForbidden());
    }
}
