package com.guilherme.agendamento.usuario.application.usecase;

import com.guilherme.agendamento.shared.exception.CredenciaisInvalidasException;
import com.guilherme.agendamento.usuario.application.port.GeradorToken;
import com.guilherme.agendamento.usuario.application.port.UsuarioRepository;
import com.guilherme.agendamento.usuario.domain.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AutenticarUsuario {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final GeradorToken geradorToken;

    public SessaoUsuario executar(String email, String senha) {
        Usuario usuario = repository.buscarPorEmail(email)
                .filter(encontrado -> passwordEncoder.matches(senha, encontrado.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);

        return new SessaoUsuario(geradorToken.gerar(usuario), usuario);
    }
}