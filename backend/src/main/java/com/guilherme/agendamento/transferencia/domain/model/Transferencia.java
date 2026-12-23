package com.guilherme.agendamento.transferencia.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class Transferencia {

    private final Long id;
    private final Conta contaOrigem;
    private final Conta contaDestino;
    private final BigDecimal valor;
    private final BigDecimal taxa;
    private final LocalDate dataTransferencia;
    private final LocalDate dataAgendamento;
}