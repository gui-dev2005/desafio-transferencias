package com.guilherme.agendamento.usuario.application.port;

import com.guilherme.agendamento.usuario.domain.model.Usuario;

public interface GeradorToken {

    String gerar(Usuario usuario);
}