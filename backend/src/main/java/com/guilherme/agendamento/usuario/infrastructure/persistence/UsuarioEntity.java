package com.guilherme.agendamento.usuario.infrastructure.persistence;

import com.guilherme.agendamento.usuario.domain.model.Usuario;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "usuarios")
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(nullable = false, unique = true, length = 10)
    private String conta;

    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    public static UsuarioEntity de(Usuario usuario) {
        return UsuarioEntity.builder()
                .id(usuario.getId())
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .senhaHash(usuario.getSenhaHash())
                .conta(usuario.getConta())
                .saldoInicial(usuario.getSaldoInicial())
                .build();
    }

    public Usuario paraModel() {
        return Usuario.builder()
                .id(id)
                .nome(nome)
                .email(email)
                .senhaHash(senhaHash)
                .conta(conta)
                .saldoInicial(saldoInicial)
                .build();
    }
}