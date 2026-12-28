package com.guilherme.agendamento.transferencia.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class Transferencia {

    private final Long id;
    private final Conta contaOrigem;
    private final Conta contaDestino;
    private final BigDecimal valor;
    private final BigDecimal taxa;
    private final LocalDate dataTransferencia;
    private final LocalDate dataAgendamento;
    private final UUID chaveIdempotencia;

    public BigDecimal getTotal() {
    return valor.add(taxa);
}

public StatusTransferencia statusPara(Conta conta, LocalDate hoje) {
    if (contaOrigem.equals(conta)) {
        return jaOcorreu(hoje) ? StatusTransferencia.ENVIADA : StatusTransferencia.A_ENVIAR;
    }
    return jaOcorreu(hoje) ? StatusTransferencia.RECEBIDA : StatusTransferencia.A_RECEBER;
}

/** Quem envia é debitado ao agendar; quem recebe é creditado na data. */
public BigDecimal impactoNoSaldo(Conta conta, LocalDate hoje) {
    if (contaOrigem.equals(conta)) {
        return getTotal().negate();
    }
    return jaOcorreu(hoje) ? valor : BigDecimal.ZERO;
}

private boolean jaOcorreu(LocalDate hoje) {
    return !dataTransferencia.isAfter(hoje);
}

public boolean temMesmosDados(Conta destino, BigDecimal outroValor, LocalDate outraData) {
    return contaDestino.equals(destino)
            && valor.compareTo(outroValor) == 0
            && dataTransferencia.equals(outraData);
}
}