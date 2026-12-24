package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.transferencia.application.port.ContaGateway;
import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.service.CalculadoraSaldo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ConsultarSaldo {

    private final TransferenciaRepository repository;
    private final ContaGateway contas;
    private final Clock clock;

    public BigDecimal executar(Conta conta) {
        return CalculadoraSaldo.calcular(
                contas.buscarSaldoInicial(conta), conta,
                repository.listarPorConta(conta), LocalDate.now(clock));
    }
}