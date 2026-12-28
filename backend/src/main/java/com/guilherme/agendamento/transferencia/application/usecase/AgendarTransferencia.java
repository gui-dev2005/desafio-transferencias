package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.application.port.ContaGateway;
import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import com.guilherme.agendamento.transferencia.domain.service.CalculadoraSaldo;
import com.guilherme.agendamento.transferencia.domain.service.CalculadoraTaxa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AgendarTransferencia {

    private final TransferenciaRepository repository;
    private final ContaGateway contas;
    private final Clock clock;

    @Transactional
    public Transferencia executar(Conta contaOrigem, Conta contaDestino, BigDecimal valor,
                                  LocalDate dataTransferencia, UUID chave) {
        // O bloqueio vem primeiro: dois envios iguais ao mesmo tempo são tratados em fila.
        BigDecimal saldoInicial = contas.bloquearEBuscarSaldoInicial(contaOrigem);

        Optional<Transferencia> existente = repository.buscarPorChave(contaOrigem, chave);
        if (existente.isPresent()) {
            return conferirReenvio(existente.get(), contaDestino, valor, dataTransferencia);
        }

        LocalDate hoje = LocalDate.now(clock);
        validarContas(contaOrigem, contaDestino);

        Transferencia transferencia = Transferencia.builder()
                .contaOrigem(contaOrigem)
                .contaDestino(contaDestino)
                .valor(valor)
                .taxa(CalculadoraTaxa.calcular(valor, hoje, dataTransferencia))
                .dataTransferencia(dataTransferencia)
                .dataAgendamento(hoje)
                .chaveIdempotencia(chave)
                .build();

        if (!contas.existe(contaDestino)) {
            throw new RegraNegocioException("A conta de destino não existe");
        }
        validarSaldo(transferencia, saldoInicial, hoje);

        return repository.salvar(transferencia);
    }

    private Transferencia conferirReenvio(Transferencia existente, Conta contaDestino,
                                          BigDecimal valor, LocalDate dataTransferencia) {
        if (!existente.temMesmosDados(contaDestino, valor, dataTransferencia)) {
            throw new RegraNegocioException("Esta chave de idempotência já foi usada em outra transferência");
        }
        return existente;
    }

    private void validarContas(Conta contaOrigem, Conta contaDestino) {
        if (contaOrigem.equals(contaDestino)) {
            throw new RegraNegocioException("A conta de destino deve ser diferente da conta de origem");
        }
    }

    private void validarSaldo(Transferencia transferencia, BigDecimal saldoInicial, LocalDate hoje) {
        Conta origem = transferencia.getContaOrigem();
        BigDecimal saldo = CalculadoraSaldo.calcular(
                saldoInicial, origem, repository.listarPorConta(origem), hoje);

        if (saldo.compareTo(transferencia.getTotal()) < 0) {
            throw new RegraNegocioException("Saldo insuficiente para o valor da transferência mais a taxa");
        }
    }
}