package com.guilherme.agendamento.usuario.application.port;

import com.guilherme.agendamento.usuario.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository {

    Usuario salvar(Usuario usuario);

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorConta(String conta);

    /** Busca o usuário e bloqueia o registro até o fim da transação. */
    Optional<Usuario> bloquearPorConta(String conta);
}