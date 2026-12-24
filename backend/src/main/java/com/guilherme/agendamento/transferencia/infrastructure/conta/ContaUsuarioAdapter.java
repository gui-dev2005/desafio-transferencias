package com.guilherme.agendamento.transferencia.infrastructure.conta;

import com.guilherme.agendamento.shared.exception.CredenciaisInvalidasException;
import com.guilherme.agendamento.transferencia.application.port.ContaGateway;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.usuario.application.port.UsuarioRepository;
import com.guilherme.agendamento.usuario.domain.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContaUsuarioAdapter implements ContaGateway {

    private final UsuarioRepository usuarioRepository;

    @Override
    public boolean existe(Conta conta) {
        return usuarioRepository.buscarPorConta(conta.getNumero()).isPresent();
    }

    @Override
    public BigDecimal buscarSaldoInicial(Conta conta) {
        return saldoInicial(usuarioRepository.buscarPorConta(conta.getNumero()));
    }

    @Override
    public BigDecimal bloquearEBuscarSaldoInicial(Conta conta) {
        return saldoInicial(usuarioRepository.bloquearPorConta(conta.getNumero()));
    }

    private BigDecimal saldoInicial(Optional<Usuario> usuario) {
        return usuario.map(Usuario::getSaldoInicial)
                .orElseThrow(() -> new CredenciaisInvalidasException("Sessão inválida. Entre novamente"));
    }
}