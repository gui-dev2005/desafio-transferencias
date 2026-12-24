package com.guilherme.agendamento.transferencia.application.usecase;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.application.port.ContaGateway;
import com.guilherme.agendamento.transferencia.application.port.TransferenciaRepository;
import com.guilherme.agendamento.transferencia.domain.exception.TaxaNaoAplicavelException;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.transferencia.domain.model.Transferencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendarTransferenciaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 23);
    private static final Conta ORIGEM = new Conta("0012345678");
    private static final Conta DESTINO = new Conta("9876543210");
    private static final BigDecimal VALOR = new BigDecimal("1000.00");

    @Mock
    private TransferenciaRepository repository;

    @Mock
    private ContaGateway contas;

    private AgendarTransferencia agendarTransferencia;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-23T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        agendarTransferencia = new AgendarTransferencia(repository, contas, clock);
    }

    @Test
    void deveAgendarComTaxaCalculada() {
        saldoDaOrigem("1012.00");
        when(repository.salvar(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Transferencia resultado = agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(5));

        assertEquals(0, new BigDecimal("12.00").compareTo(resultado.getTaxa()));
        assertEquals(HOJE, resultado.getDataAgendamento());
        verify(repository).salvar(any());
    }

    @Test
    void naoDeveAgendarSemSaldoParaATaxa() {
        saldoDaOrigem("1011.99");

        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(5)));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarParaContaInexistente() {
        when(contas.existe(DESTINO)).thenReturn(false);

        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(5)));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarSemTaxaAplicavel() {
        assertThrows(TaxaNaoAplicavelException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(51)));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarComDataNoPassado() {
        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.minusDays(1)));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarParaAMesmaConta() {
        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, ORIGEM, VALOR, HOJE.plusDays(5)));

        verify(repository, never()).salvar(any());
    }

    private void saldoDaOrigem(String saldo) {
        when(contas.existe(DESTINO)).thenReturn(true);
        when(contas.bloquearEBuscarSaldoInicial(ORIGEM)).thenReturn(new BigDecimal(saldo));
        when(repository.listarPorConta(ORIGEM)).thenReturn(List.of());
    }
}