package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.guilherme.agendamento.transferencia.application.usecase.AgendarTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.ListarExtrato;
import com.guilherme.agendamento.transferencia.domain.exception.TaxaNaoAplicavelException;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferenciaController.class)
class TransferenciaControllerTest {

    private static final String URL = "/api/transferencias";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AgendarTransferencia agendarTransferencia;

    @MockBean
    private ListarExtrato listarExtrato;

    @Test
    void deveRetornar201AoAgendar() throws Exception {
        when(agendarTransferencia.executar(any(), any(), any(), any())).thenReturn(transferencia());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("0012345678")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.taxa").value(12.00));
    }

    @Test
    void deveRetornar400QuandoContaForInvalida() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.contaOrigem").exists());
    }

    @Test
    void deveRetornar422QuandoNaoHouverTaxa() throws Exception {
        when(agendarTransferencia.executar(any(), any(), any(), any()))
                .thenThrow(new TaxaNaoAplicavelException(51));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("0012345678")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    void deveListarExtrato() throws Exception {
        when(listarExtrato.executar()).thenReturn(List.of(transferencia()));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contaOrigem").value("0012345678"));
    }

    private String json(String contaOrigem) {
        return "{\"contaOrigem\":\"" + contaOrigem + "\","
                + "\"contaDestino\":\"9876543210\","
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
}