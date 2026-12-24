package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.transferencia.domain.model.StatusTransferencia;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.Value;

@Value
public class ItemExtrato {

    Transferencia transferencia;
    StatusTransferencia status;
}