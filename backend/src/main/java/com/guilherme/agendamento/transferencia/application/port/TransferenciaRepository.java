package com.guilherme.agendamento.transferencia.application.port;

import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;

import java.util.List;

public interface TransferenciaRepository {

    Transferencia salvar(Transferencia transferencia);

    List<Transferencia> listarPorConta(Conta conta);
}