package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.guilherme.agendamento.transferencia.application.usecase.ItemExtrato;
import com.guilherme.agendamento.transferencia.domain.model.StatusTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.AgendarTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.ListarExtrato;
import com.guilherme.agendamento.transferencia.application.usecase.SimularTaxa;
import com.guilherme.agendamento.transferencia.domain.exception.TaxaNaoAplicavelException;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import com.guilherme.agendamento.usuario.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferenciaController.class)
@Import(SecurityConfig.class)
class TransferenciaControllerTest {

        private static final String URL = "/api/transferencias";

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private AgendarTransferencia agendarTransferencia;

        @MockBean
        private ListarExtrato listarExtrato;

        @MockBean
        private SimularTaxa simularTaxa;

        @Test
        void deveRetornar201AoAgendar() throws Exception {
                when(agendarTransferencia.executar(any(), any(), any(), any(), any())).thenReturn(transferencia());

                mockMvc.perform(post(URL).header("Idempotency-Key", UUID.randomUUID().toString())
                                .with(jwt().jwt(token -> token.claim("conta", "0012345678")))
                                .contentType(MediaType.APPLICATION_JSON).content(json("0012345678")))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.taxa").value(12.00));
        }

        @Test
        void deveRetornar400QuandoContaForInvalida() throws Exception {
                mockMvc.perform(post(URL).header("Idempotency-Key", UUID.randomUUID().toString())
                                .with(jwt().jwt(token -> token.claim("conta", "0012345678")))
                                .contentType(MediaType.APPLICATION_JSON).content(json("123")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.campos.contaDestino").exists());
        }

        @Test
        void deveRetornar422QuandoNaoHouverTaxa() throws Exception {
                when(agendarTransferencia.executar(any(), any(), any(), any(), any()))
                                .thenThrow(new TaxaNaoAplicavelException(51));

                mockMvc.perform(post(URL).header("Idempotency-Key", UUID.randomUUID().toString())
                                .with(jwt().jwt(token -> token.claim("conta", "0012345678")))
                                .contentType(MediaType.APPLICATION_JSON).content(json("0012345678")))
                                .andExpect(status().isUnprocessableEntity())
                                .andExpect(jsonPath("$.mensagem").isNotEmpty());
        }

        @Test
        void deveListarExtrato() throws Exception {
                when(listarExtrato.executar(any()))
                                .thenReturn(List.of(new ItemExtrato(transferencia(), StatusTransferencia.A_ENVIAR)));

                mockMvc.perform(get(URL).with(jwt().jwt(token -> token.claim("conta", "0012345678"))))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].contaOrigem").value("0012345678"));
        }

        private String json(String contaDestino) {
                return "{\"contaDestino\":\"" + contaDestino + "\","
                                + "\"valor\":1000.00,"
                                + "\"dataTransferencia\":\"2026-12-28\"}";
        }

        private Transferencia transferencia() {
                return Transferencia.builder()
                                .id(1L)
                                .contaOrigem(new Conta("0012345678"))
                                .contaDestino(new Conta("9876543210"))
                                .valor(new BigDecimal("1000.00"))
                                .taxa(new BigDecimal("12.00"))
                                .dataTransferencia(LocalDate.of(2026, 12, 28))
                                .dataAgendamento(LocalDate.of(2026, 12, 23))
                                .build();
        }

        @Test
        void deveSimularTaxaETotal() throws Exception {
                when(simularTaxa.executar(any(), any())).thenReturn(new BigDecimal("12.00"));

                mockMvc.perform(post(URL + "/simulacao").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                                .content("{\"valor\":1000.00,\"dataTransferencia\":\"2026-12-28\"}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.taxa").value(12.00))
                                .andExpect(jsonPath("$.total").value(1012.00));
        }

        @Test
        void deveRetornar400SemChaveDeIdempotencia() throws Exception {
                mockMvc.perform(post(URL).with(jwt()).contentType(MediaType.APPLICATION_JSON)
                                .content(json("9876543210")))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.mensagem").isNotEmpty());
        }
}