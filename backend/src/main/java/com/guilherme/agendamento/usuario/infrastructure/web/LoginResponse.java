package com.guilherme.agendamento.usuario.infrastructure.web;

import lombok.Value;

@Value
public class LoginResponse {

    String token;
    String nome;
    String conta;
}