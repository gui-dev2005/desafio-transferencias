package com.guilherme.agendamento.transferencia.infrastructure.web;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class ContaResponse {

    String conta;
    BigDecimal saldo;
}