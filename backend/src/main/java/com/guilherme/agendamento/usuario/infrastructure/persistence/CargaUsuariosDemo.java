package com.guilherme.agendamento.usuario.infrastructure.persistence;

import com.guilherme.agendamento.usuario.application.port.UsuarioRepository;
import com.guilherme.agendamento.usuario.domain.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CargaUsuariosDemo implements ApplicationRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String senha;
    private final BigDecimal saldoInicial;

    public CargaUsuariosDemo(UsuarioRepository repository,
                             PasswordEncoder passwordEncoder,
                             @Value("${app.demo.senha}") String senha,
                             @Value("${app.saldo-inicial}") BigDecimal saldoInicial) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.senha = senha;
        this.saldoInicial = saldoInicial;
    }

    @Override
    public void run(ApplicationArguments args) {
        criar("Ana", "ana@example.com", "0012345678");
        criar("Bruno", "bruno@example.com", "9876543210");
    }

    private void criar(String nome, String email, String conta) {
        repository.salvar(Usuario.builder()
                .nome(nome)
                .email(email)
                .senhaHash(passwordEncoder.encode(senha))
                .conta(conta)
                .saldoInicial(saldoInicial)
                .build());
    }
}