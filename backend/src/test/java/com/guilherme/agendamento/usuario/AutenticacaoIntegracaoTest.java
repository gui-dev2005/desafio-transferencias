package com.guilherme.agendamento.usuario;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "app.demo.senha=senha-de-teste")
@AutoConfigureMockMvc
class AutenticacaoIntegracaoTest {

    private static final String EXTRATO = "/api/transferencias";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Test
    void deveGerarTokenValidoPor15Minutos() throws Exception {
        String resposta = login("senha-de-teste").andReturn().getResponse().getContentAsString();
        Jwt jwt = jwtDecoder.decode(JsonPath.read(resposta, "$.token"));

        assertEquals(Duration.ofMinutes(15), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
    }

    @Test
    void deveAcessarAApiComOTokenDoLogin() throws Exception {
        String resposta = login("senha-de-teste")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conta").value("0012345678"))
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(resposta, "$.token");

        mockMvc.perform(get(EXTRATO).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deveRecusarSenhaErrada() throws Exception {
        login("errada").andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarAcessoSemToken() throws Exception {
        mockMvc.perform(get(EXTRATO)).andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarTokenInvalido() throws Exception {
        mockMvc.perform(get(EXTRATO).header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveCadastrarComSaldoInicial() throws Exception {
        String resposta = cadastrar("carla@example.com")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(resposta, "$.token");

        mockMvc.perform(get("/api/conta").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(10000.00));
    }

    @Test
    void deveRecusarEmailRepetido() throws Exception {
        cadastrar("ana@example.com").andExpect(status().isUnprocessableEntity());
    }

    private ResultActions cadastrar(String email) throws Exception {
        return mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Teste\",\"email\":\"" + email + "\",\"senha\":\"senha-de-teste\"}"));
    }

    private ResultActions login(String senha) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"ana@example.com\",\"senha\":\"" + senha + "\"}"));
    }
}