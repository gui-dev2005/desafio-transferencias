package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListarExtrato {

    private final TransferenciaRepository repository;

    public List<Transferencia> executar() {
        return repository.listarTodas();
    }
}