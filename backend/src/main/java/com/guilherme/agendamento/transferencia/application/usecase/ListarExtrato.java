package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ListarExtrato {

    private final TransferenciaRepository repository;
    private final Clock clock;

    public List<ItemExtrato> executar(Conta conta) {
        LocalDate hoje = LocalDate.now(clock);

        return repository.listarPorConta(conta).stream()
                .map(transferencia -> new ItemExtrato(transferencia, transferencia.statusPara(conta, hoje)))
                .collect(Collectors.toList());
    }
}