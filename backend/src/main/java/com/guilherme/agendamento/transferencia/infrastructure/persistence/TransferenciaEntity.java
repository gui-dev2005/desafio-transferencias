package com.guilherme.agendamento.transferencia.infrastructure.persistence;

import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transferencias")
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TransferenciaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conta_origem", nullable = false, length = 10)
    private String contaOrigem;

    @Column(name = "conta_destino", nullable = false, length = 10)
    private String contaDestino;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal taxa;

    @Column(name = "data_transferencia", nullable = false)
    private LocalDate dataTransferencia;

    @Column(name = "data_agendamento", nullable = false)
    private LocalDate dataAgendamento;

    public static TransferenciaEntity de(Transferencia transferencia) {
        return TransferenciaEntity.builder()
                .id(transferencia.getId())
                .contaOrigem(transferencia.getContaOrigem().getNumero())
                .contaDestino(transferencia.getContaDestino().getNumero())
                .valor(transferencia.getValor())
                .taxa(transferencia.getTaxa())
                .dataTransferencia(transferencia.getDataTransferencia())
                .dataAgendamento(transferencia.getDataAgendamento())
                .build();
    }

    public Transferencia paraModel() {
        return Transferencia.builder()
                .id(id)
                .contaOrigem(new Conta(contaOrigem))
                .contaDestino(new Conta(contaDestino))
                .valor(valor)
                .taxa(taxa)
                .dataTransferencia(dataTransferencia)
                .dataAgendamento(dataAgendamento)
                .build();
    }
}