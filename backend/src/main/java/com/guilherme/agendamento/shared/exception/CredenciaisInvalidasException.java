package com.guilherme.agendamento.shared.exception;

public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() {
        this("E-mail ou senha inválidos");
    }

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}