package com.guilherme.agendamento.usuario.infrastructure.web;

import com.guilherme.agendamento.usuario.application.usecase.CadastrarUsuario;
import com.guilherme.agendamento.usuario.application.usecase.SessaoUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final CadastrarUsuario cadastrarUsuario;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse cadastrar(@Valid @RequestBody CadastroRequest request) {
        SessaoUsuario sessao = cadastrarUsuario.executar(
                request.getNome(), request.getEmail(), request.getSenha());

        return new LoginResponse(
                sessao.getToken(),
                sessao.getUsuario().getNome(),
                sessao.getUsuario().getConta());
    }
}