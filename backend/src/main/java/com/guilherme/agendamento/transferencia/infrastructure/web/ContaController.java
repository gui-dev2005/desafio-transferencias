package com.guilherme.agendamento.transferencia.infrastructure.web;

import com.guilherme.agendamento.transferencia.application.usecase.ConsultarSaldo;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conta")
@RequiredArgsConstructor
public class ContaController {

    private final ConsultarSaldo consultarSaldo;

    @GetMapping
    public ContaResponse consultar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        Conta conta = new Conta(jwt.getClaimAsString("conta"));
        return new ContaResponse(conta.getNumero(), consultarSaldo.executar(conta));
    }
}