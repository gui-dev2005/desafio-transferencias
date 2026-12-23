package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.exception.TaxaNaoAplicavelException;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.FaixaTaxa;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AgendarTransferencia {

    private final TransferenciaRepository repository;
    private final Clock clock;

    public Transferencia executar(Conta contaOrigem, Conta contaDestino,
                                  BigDecimal valor, LocalDate dataTransferencia) {
        LocalDate hoje = LocalDate.now(clock);

        validar(contaOrigem, contaDestino, dataTransferencia, hoje);

        Transferencia transferencia = Transferencia.builder()
                .contaOrigem(contaOrigem)
                .contaDestino(contaDestino)
                .valor(valor)
                .taxa(calcularTaxa(valor, hoje, dataTransferencia))
                .dataTransferencia(dataTransferencia)
                .dataAgendamento(hoje)
                .build();

        return repository.salvar(transferencia);
    }

    private void validar(Conta contaOrigem, Conta contaDestino,
                         LocalDate dataTransferencia, LocalDate hoje) {
        if (contaOrigem.equals(contaDestino)) {
            throw new RegraNegocioException("A conta de destino deve ser diferente da conta de origem");
        }
        if (dataTransferencia.isBefore(hoje)) {
            throw new RegraNegocioException("A data da transferência não pode estar no passado");
        }
    }

    private BigDecimal calcularTaxa(BigDecimal valor, LocalDate hoje, LocalDate dataTransferencia) {
        long dias = ChronoUnit.DAYS.between(hoje, dataTransferencia);

        return FaixaTaxa.para(dias)
                .orElseThrow(() -> new TaxaNaoAplicavelException(dias))
                .calcular(valor);
    }
}