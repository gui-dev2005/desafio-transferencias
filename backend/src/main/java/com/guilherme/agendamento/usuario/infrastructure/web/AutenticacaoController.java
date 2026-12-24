package com.guilherme.agendamento.usuario.infrastructure.web;

import com.guilherme.agendamento.usuario.application.usecase.AutenticarUsuario;
import com.guilherme.agendamento.usuario.application.usecase.SessaoUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AutenticacaoController {

    private final AutenticarUsuario autenticarUsuario;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        SessaoUsuario sessao = autenticarUsuario.executar(request.getEmail(), request.getSenha());

        return new LoginResponse(
                sessao.getToken(),
                sessao.getUsuario().getNome(),
                sessao.getUsuario().getConta());
    }
}