package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.guilherme.agendamento.transferencia.application.usecase.AgendarTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.ListarExtrato;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transferencias")
@RequiredArgsConstructor
public class TransferenciaController {

    private final AgendarTransferencia agendarTransferencia;
    private final ListarExtrato listarExtrato;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferenciaResponse agendar(@Valid @RequestBody TransferenciaRequest request) {
        Transferencia transferencia = agendarTransferencia.executar(
                new Conta(request.getContaOrigem()),
                new Conta(request.getContaDestino()),
                request.getValor(),
                request.getDataTransferencia());

        return TransferenciaResponse.de(transferencia);
    }

    @GetMapping
    public List<TransferenciaResponse> listar() {
        return listarExtrato.executar().stream()
                .map(TransferenciaResponse::de)
                .collect(Collectors.toList());
    }
}