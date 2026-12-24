package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.guilherme.agendamento.transferencia.application.usecase.ItemExtrato;
import com.guilherme.agendamento.transferencia.domain.model.StatusTransferencia;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransferenciaResponse {

    Long id;
    String contaOrigem;
    String contaDestino;
    BigDecimal valor;
    BigDecimal taxa;
    LocalDate dataTransferencia;
    LocalDate dataAgendamento;
    StatusTransferencia status;

    public static TransferenciaResponse de(Transferencia transferencia) {
        return de(transferencia, null);
    }

    public static TransferenciaResponse de(ItemExtrato item) {
        return de(item.getTransferencia(), item.getStatus());
    }

    private static TransferenciaResponse de(Transferencia transferencia, StatusTransferencia status) {
        return TransferenciaResponse.builder()
                .id(transferencia.getId())
                .contaOrigem(transferencia.getContaOrigem().getNumero())
                .contaDestino(transferencia.getContaDestino().getNumero())
                .valor(transferencia.getValor())
                .taxa(transferencia.getTaxa())
                .dataTransferencia(transferencia.getDataTransferencia())
                .dataAgendamento(transferencia.getDataAgendamento())
                .status(status)
                .build();
    }
}