package com.guilherme.agendamento.transferencia.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransferenciaJpaRepository extends JpaRepository<TransferenciaEntity, Long> {

    List<TransferenciaEntity> findAllByContaOrigemOrContaDestinoOrderByIdDesc(String contaOrigem, String contaDestino);

    Optional<TransferenciaEntity> findByContaOrigemAndChaveIdempotencia(String contaOrigem, String chaveIdempotencia);
}