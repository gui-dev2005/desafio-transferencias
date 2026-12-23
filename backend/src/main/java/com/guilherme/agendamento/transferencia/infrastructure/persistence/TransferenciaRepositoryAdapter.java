package com.guilherme.agendamento.transferencia.infrastructure.persistence;

import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TransferenciaRepositoryAdapter implements TransferenciaRepository {

    private final TransferenciaJpaRepository jpaRepository;

    @Override
    public Transferencia salvar(Transferencia transferencia) {
        return jpaRepository.save(TransferenciaEntity.de(transferencia)).paraModel();
    }

    @Override
    public List<Transferencia> listarTodas() {
        return jpaRepository.findAllByOrderByIdDesc().stream()
                .map(TransferenciaEntity::paraModel)
                .collect(Collectors.toList());
    }
}