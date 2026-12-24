package com.guilherme.agendamento.transferencia.domain.service;

import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class CalculadoraSaldo {

    private CalculadoraSaldo() {
    }

    public static BigDecimal calcular(BigDecimal saldoInicial, Conta conta,
                                      List<Transferencia> transferencias, LocalDate hoje) {
        return transferencias.stream()
                .map(transferencia -> transferencia.impactoNoSaldo(conta, hoje))
                .reduce(saldoInicial, BigDecimal::add);
    }
}