package com.guilherme.agendamento.usuario.infrastructure.persistence;

import com.guilherme.agendamento.usuario.application.port.UsuarioRepository;
import com.guilherme.agendamento.usuario.domain.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    @Override
    public Usuario salvar(Usuario usuario) {
        return jpaRepository.save(UsuarioEntity.de(usuario)).paraModel();
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return jpaRepository.findByEmailIgnoreCase(email).map(UsuarioEntity::paraModel);
    }

    @Override
    public Optional<Usuario> buscarPorConta(String conta) {
        return jpaRepository.findByConta(conta).map(UsuarioEntity::paraModel);
    }

    @Override
    public Optional<Usuario> bloquearPorConta(String conta) {
        return jpaRepository.bloquearPorConta(conta).map(UsuarioEntity::paraModel);
    }
}