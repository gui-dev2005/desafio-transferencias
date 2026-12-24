package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.transferencia.domain.service.CalculadoraTaxa;
import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.application.port.ContaGateway;
import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.exception.TaxaNaoAplicavelException;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.FaixaTaxa;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import com.guilherme.agendamento.transferencia.domain.service.CalculadoraSaldo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AgendarTransferencia {

    private final TransferenciaRepository repository;
    private final ContaGateway contas;
    private final Clock clock;

    @Transactional
    public Transferencia executar(Conta contaOrigem, Conta contaDestino,
                                  BigDecimal valor, LocalDate dataTransferencia) {
        LocalDate hoje = LocalDate.now(clock);

        validar(contaOrigem, contaDestino);

        Transferencia transferencia = Transferencia.builder()
                .contaOrigem(contaOrigem)
                .contaDestino(contaDestino)
                .valor(valor)
                .taxa(CalculadoraTaxa.calcular(valor, hoje, dataTransferencia))
                .dataTransferencia(dataTransferencia)
                .dataAgendamento(hoje)
                .build();

        if (!contas.existe(contaDestino)) {
            throw new RegraNegocioException("A conta de destino não existe");
        }
        validarSaldo(transferencia, hoje);

        return repository.salvar(transferencia);
    }

    private void validar(Conta contaOrigem, Conta contaDestino) {
    if (contaOrigem.equals(contaDestino)) {
        throw new RegraNegocioException("A conta de destino deve ser diferente da conta de origem");
    }
}

    private void validarSaldo(Transferencia transferencia, LocalDate hoje) {
        Conta origem = transferencia.getContaOrigem();
        BigDecimal saldoInicial = contas.bloquearEBuscarSaldoInicial(origem);
        BigDecimal saldo = CalculadoraSaldo.calcular(
                saldoInicial, origem, repository.listarPorConta(origem), hoje);

        if (saldo.compareTo(transferencia.getTotal()) < 0) {
            throw new RegraNegocioException("Saldo insuficiente para o valor da transferência mais a taxa");
        }
    }
}