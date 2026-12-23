package com.guilherme.agendamento.transferencia.domain.exception;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;

public class TaxaNaoAplicavelException extends RegraNegocioException {
    public TaxaNaoAplicavelException(long dias) {
        super("Não há taxa aplicável para transferência em " + dias + " dias");
    }
}