package com.guilherme.agendamento.transferencia;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.application.usecase.AgendarTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.ConsultarSaldo;
import com.guilherme.agendamento.transferencia.application.usecase.ListarExtrato;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.usuario.application.usecase.CadastrarUsuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ConcorrenciaIntegracaoTest {

    @Autowired
    private CadastrarUsuario cadastrarUsuario;

    @Autowired
    private AgendarTransferencia agendarTransferencia;

    @Autowired
    private ConsultarSaldo consultarSaldo;

    @Autowired
    private ListarExtrato listarExtrato;

    @Autowired
    private Clock clock;

    @Test
    void naoDeveGastarOMesmoSaldoDuasVezes() throws Exception {
        Conta origem = novaConta("origem@example.com");
        Conta destino = novaConta("destino@example.com");

        List<Optional<Long>> ids = agendarAoMesmoTempo(
                origem, destino, "6000.00", UUID.randomUUID(), UUID.randomUUID());

        assertTrue(ids.get(0).isPresent() ^ ids.get(1).isPresent(),
                "Apenas uma das transferências deve ser aceita");
        assertTrue(consultarSaldo.executar(origem).signum() >= 0);
    }

    @Test
    void deveAgendarUmaSoVezQuandoAChaveSeRepete() throws Exception {
        Conta origem = novaConta("origem.chave@example.com");
        Conta destino = novaConta("destino.chave@example.com");
        UUID chave = UUID.randomUUID();

        List<Optional<Long>> ids = agendarAoMesmoTempo(origem, destino, "1000.00", chave, chave);

        assertTrue(ids.get(0).isPresent());
        assertEquals(ids.get(0), ids.get(1));
        assertEquals(1, listarExtrato.executar(origem).size());
    }

    private List<Optional<Long>> agendarAoMesmoTempo(Conta origem, Conta destino, String valor,
                                                     UUID primeiraChave, UUID segundaChave) throws Exception {
        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Optional<Long>> primeira = executor.submit(
                    () -> agendar(origem, destino, valor, primeiraChave, largada));
            Future<Optional<Long>> segunda = executor.submit(
                    () -> agendar(origem, destino, valor, segundaChave, largada));
            largada.countDown();

            return List.of(primeira.get(), segunda.get());
        } finally {
            executor.shutdownNow();
        }
    }

    private Optional<Long> agendar(Conta origem, Conta destino, String valor,
                                   UUID chave, CountDownLatch largada) throws InterruptedException {
        largada.await();
        try {
            return Optional.of(agendarTransferencia.executar(origem, destino,
                    new BigDecimal(valor), LocalDate.now(clock).plusDays(5), chave).getId());
        } catch (RegraNegocioException ex) {
            return Optional.empty();
        }
    }

    private Conta novaConta(String email) {
        return new Conta(cadastrarUsuario.executar("Teste", email, "senha-de-teste").getUsuario().getConta());
    }
}