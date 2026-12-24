package com.guilherme.agendamento.transferencia.domain.service;

import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraSaldoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 23);
    private static final Conta ANA = new Conta("0012345678");
    private static final Conta BRUNO = new Conta("9876543210");

    @Test
    void deveDebitarValorETaxaDeQuemEnviaAoAgendar() {
        assertSaldo("8988.00", ANA, HOJE.plusDays(5));
    }

    @Test
    void naoDeveCreditarQuemRecebeAntesDaData() {
        assertSaldo("10000.00", BRUNO, HOJE.plusDays(5));
    }

    @Test
    void deveCreditarQuemRecebeNaData() {
        assertSaldo("11000.00", BRUNO, HOJE);
    }

    private void assertSaldo(String esperado, Conta conta, LocalDate data) {
        Transferencia transferencia = Transferencia.builder()
                .contaOrigem(ANA)
                .contaDestino(BRUNO)
                .valor(new BigDecimal("1000.00"))
                .taxa(new BigDecimal("12.00"))
                .dataTransferencia(data)
                .dataAgendamento(HOJE)
                .build();

        BigDecimal saldo = CalculadoraSaldo.calcular(
                new BigDecimal("10000.00"), conta, List.of(transferencia), HOJE);

        assertEquals(0, new BigDecimal(esperado).compareTo(saldo));
    }
}