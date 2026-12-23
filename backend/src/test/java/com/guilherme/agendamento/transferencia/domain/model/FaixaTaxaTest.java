package com.guilherme.agendamento.transferencia.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaixaTaxaTest {

    @ParameterizedTest
    @CsvSource({
        "1000.00, 0, 28.00",
        "1000.00, 1, 12.00",
        "1000.00, 10, 12.00",
        "1000.00, 11, 82.00",
        "1000.00, 20, 82.00",
        "1000.00, 21, 69.00",
        "1000.00, 30, 69.00",
        "1000.00, 31, 47.00",
        "1000.00, 40, 47.00",
        "1000.00, 41, 17.00",
        "1000.00, 50, 17.00",
        "12.50, 15, 1.02"
    })
    void deveCalcularTaxa(BigDecimal valor, long dias, BigDecimal esperado) {
        BigDecimal taxa = FaixaTaxa.para(dias).orElseThrow().calcular(valor);

        assertEquals(0, esperado.compareTo(taxa));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 51})
    void naoDeveEncontrarFaixa(long dias) {
        assertTrue(FaixaTaxa.para(dias).isEmpty());
    }
}