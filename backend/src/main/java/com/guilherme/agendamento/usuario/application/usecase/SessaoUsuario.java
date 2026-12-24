package com.guilherme.agendamento.usuario.application.usecase;

import com.guilherme.agendamento.usuario.domain.model.Usuario;
import lombok.Value;

@Value
public class SessaoUsuario {

    String token;
    Usuario usuario;
}