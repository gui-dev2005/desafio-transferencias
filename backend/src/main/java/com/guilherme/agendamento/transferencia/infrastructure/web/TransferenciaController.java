package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.guilherme.agendamento.transferencia.application.usecase.AgendarTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.ItemExtrato;
import com.guilherme.agendamento.transferencia.application.usecase.ListarExtrato;
import com.guilherme.agendamento.transferencia.application.usecase.SimularTaxa;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transferencias")
@RequiredArgsConstructor
public class TransferenciaController {

    private final AgendarTransferencia agendarTransferencia;
    private final ListarExtrato listarExtrato;
    private final SimularTaxa simularTaxa;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferenciaResponse agendar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestHeader("Idempotency-Key") UUID chave,
            @Valid @RequestBody TransferenciaRequest request) {
        Transferencia transferencia = agendarTransferencia.executar(
                contaLogada(jwt),
                new Conta(request.getContaDestino()),
                request.getValor(),
                request.getDataTransferencia(),
                chave);

        return TransferenciaResponse.de(transferencia);
    }

    @GetMapping
    public List<TransferenciaResponse> listar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        List<TransferenciaResponse> resposta = new ArrayList<>();
        for (ItemExtrato item : listarExtrato.executar(contaLogada(jwt))) {
            resposta.add(TransferenciaResponse.de(item));
        }
        return resposta;
    }

    private Conta contaLogada(Jwt jwt) {
        return new Conta(jwt.getClaimAsString("conta"));
    }

    @PostMapping("/simulacao")
    public SimulacaoResponse simular(@Valid @RequestBody SimulacaoRequest request) {
        BigDecimal taxa = simularTaxa.executar(request.getValor(), request.getDataTransferencia());
        return new SimulacaoResponse(taxa, request.getValor().add(taxa));
    }
}