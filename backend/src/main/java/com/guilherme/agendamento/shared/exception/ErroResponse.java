package com.guilherme.agendamento.shared.exception;

import lombok.Value;

import java.util.Map;

@Value
public class ErroResponse {

    String mensagem;
    Map<String, String> campos;
}