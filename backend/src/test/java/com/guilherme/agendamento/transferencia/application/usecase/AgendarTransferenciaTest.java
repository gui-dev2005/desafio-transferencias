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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
    private static final UUID CHAVE = UUID.fromString("3f2b8c1e-5d4a-4e6f-9a7b-1c2d3e4f5a6b");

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

        Transferencia resultado = agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(5), CHAVE);

        assertEquals(0, new BigDecimal("12.00").compareTo(resultado.getTaxa()));
        assertEquals(HOJE, resultado.getDataAgendamento());
        verify(repository).salvar(any());
    }

    @Test
    void naoDeveAgendarSemSaldoParaATaxa() {
        saldoDaOrigem("1011.99");

        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(5), CHAVE));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarParaContaInexistente() {
        when(contas.existe(DESTINO)).thenReturn(false);

        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(5), CHAVE));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarSemTaxaAplicavel() {
        assertThrows(TaxaNaoAplicavelException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.plusDays(51), CHAVE));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarComDataNoPassado() {
        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, DESTINO, VALOR, HOJE.minusDays(1), CHAVE));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveAgendarParaAMesmaConta() {
        assertThrows(RegraNegocioException.class,
                () -> agendarTransferencia.executar(ORIGEM, ORIGEM, VALOR, HOJE.plusDays(5), CHAVE));

        verify(repository, never()).salvar(any());
    }

    private void saldoDaOrigem(String saldo) {
        when(contas.existe(DESTINO)).thenReturn(true);
        when(contas.bloquearEBuscarSaldoInicial(ORIGEM)).thenReturn(new BigDecimal(saldo));
        when(repository.listarPorConta(ORIGEM)).thenReturn(List.of());
    }

    @Test
    void deveDevolverAMesmaTransferenciaNoReenvio() {
        Transferencia original = jaAgendada();

        assertSame(original, agendarTransferencia.executar(
                ORIGEM, DESTINO, new BigDecimal("1000.0"), HOJE.plusDays(5), CHAVE));

        verify(repository, never()).salvar(any());
    }

    @Test
    void naoDeveReutilizarAChaveComOutrosDados() {
        jaAgendada();

        assertThrows(RegraNegocioException.class, () -> agendarTransferencia.executar(
                ORIGEM, DESTINO, new BigDecimal("2000.00"), HOJE.plusDays(5), CHAVE));

        verify(repository, never()).salvar(any());
    }

    private Transferencia jaAgendada() {
        Transferencia original = Transferencia.builder()
                .contaOrigem(ORIGEM)
                .contaDestino(DESTINO)
                .valor(VALOR)
                .dataTransferencia(HOJE.plusDays(5))
                .chaveIdempotencia(CHAVE)
                .build();
        when(repository.buscarPorChave(ORIGEM, CHAVE)).thenReturn(Optional.of(original));
        return original;
    }
}