package com.guilherme.agendamento.transferencia.domain.service;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.domain.exception.TaxaNaoAplicavelException;
import com.guilherme.agendamento.transferencia.domain.model.FaixaTaxa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class CalculadoraTaxa {

    private CalculadoraTaxa() {
    }

    public static BigDecimal calcular(BigDecimal valor, LocalDate hoje, LocalDate dataTransferencia) {
        if (dataTransferencia.isBefore(hoje)) {
            throw new RegraNegocioException("A data da transferência não pode estar no passado");
        }

        long dias = ChronoUnit.DAYS.between(hoje, dataTransferencia);
        return FaixaTaxa.para(dias)
                .orElseThrow(() -> new TaxaNaoAplicavelException(dias))
                .calcular(valor);
    }
}