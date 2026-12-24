package com.guilherme.agendamento.usuario.application.usecase;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.usuario.application.port.GeradorToken;
import com.guilherme.agendamento.usuario.application.port.UsuarioRepository;
import com.guilherme.agendamento.usuario.domain.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CadastrarUsuario {

    private static final long LIMITE_CONTA = 10_000_000_000L;

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final GeradorToken geradorToken;
    private final BigDecimal saldoInicial;

    public CadastrarUsuario(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                            GeradorToken geradorToken,
                            @Value("${app.saldo-inicial}") BigDecimal saldoInicial) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.geradorToken = geradorToken;
        this.saldoInicial = saldoInicial;
    }

    public SessaoUsuario executar(String nome, String email, String senha) {
        if (repository.buscarPorEmail(email).isPresent()) {
            throw new RegraNegocioException("Este e-mail já está cadastrado");
        }

        Usuario usuario = repository.salvar(Usuario.builder()
                .nome(nome)
                .email(email)
                .senhaHash(passwordEncoder.encode(senha))
                .conta(gerarConta())
                .saldoInicial(saldoInicial)
                .build());

        return new SessaoUsuario(geradorToken.gerar(usuario), usuario);
    }

    private String gerarConta() {
        String conta;
        do {
            conta = String.format("%010d", ThreadLocalRandom.current().nextLong(LIMITE_CONTA));
        } while (repository.buscarPorConta(conta).isPresent());
        return conta;
    }
}