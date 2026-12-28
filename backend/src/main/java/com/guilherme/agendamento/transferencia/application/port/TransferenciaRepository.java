package com.guilherme.agendamento.transferencia.application.port;

import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferenciaRepository {

    Transferencia salvar(Transferencia transferencia);

    List<Transferencia> listarPorConta(Conta conta);

    Optional<Transferencia> buscarPorChave(Conta contaOrigem, UUID chave);
}