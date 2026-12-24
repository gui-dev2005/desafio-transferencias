package com.guilherme.agendamento.usuario.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class Usuario {

    private final Long id;
    private final String nome;
    private final String email;
    private final String senhaHash;
    private final String conta;
    private final BigDecimal saldoInicial;
}