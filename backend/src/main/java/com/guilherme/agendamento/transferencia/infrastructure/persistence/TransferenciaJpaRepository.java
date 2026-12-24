package com.guilherme.agendamento.transferencia.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferenciaJpaRepository extends JpaRepository<TransferenciaEntity, Long> {

    List<TransferenciaEntity> findAllByContaOrigemOrContaDestinoOrderByIdDesc(String contaOrigem, String contaDestino);
}