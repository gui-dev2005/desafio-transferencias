package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class TransferenciaResponse {

    Long id;
    String contaOrigem;
    String contaDestino;
    BigDecimal valor;
    BigDecimal taxa;
    LocalDate dataTransferencia;
    LocalDate dataAgendamento;

    public static TransferenciaResponse de(Transferencia transferencia) {
        return TransferenciaResponse.builder()
                .id(transferencia.getId())
                .contaOrigem(transferencia.getContaOrigem().getNumero())
                .contaDestino(transferencia.getContaDestino().getNumero())
                .valor(transferencia.getValor())
                .taxa(transferencia.getTaxa())
                .dataTransferencia(transferencia.getDataTransferencia())
                .dataAgendamento(transferencia.getDataAgendamento())
                .build();
    }
}