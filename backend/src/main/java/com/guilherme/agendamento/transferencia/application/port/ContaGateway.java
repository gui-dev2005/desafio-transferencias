package com.guilherme.agendamento.transferencia.application.port;

import com.guilherme.agendamento.transferencia.domain.model.Conta;

import java.math.BigDecimal;

public interface ContaGateway {

    boolean existe(Conta conta);

    BigDecimal buscarSaldoInicial(Conta conta);

    /** Bloqueia a conta até o fim da transação, para evitar gasto duplicado do saldo. */
    BigDecimal bloquearEBuscarSaldoInicial(Conta conta);
}