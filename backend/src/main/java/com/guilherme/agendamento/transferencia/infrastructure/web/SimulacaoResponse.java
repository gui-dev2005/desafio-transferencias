package com.guilherme.agendamento.transferencia.infrastructure.web;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class SimulacaoResponse {

    BigDecimal taxa;
    BigDecimal total;
}