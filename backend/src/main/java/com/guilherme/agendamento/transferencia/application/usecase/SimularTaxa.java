package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.transferencia.domain.service.CalculadoraTaxa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class SimularTaxa {

    private final Clock clock;

    public BigDecimal executar(BigDecimal valor, LocalDate dataTransferencia) {
        return CalculadoraTaxa.calcular(valor, LocalDate.now(clock), dataTransferencia);
    }
}