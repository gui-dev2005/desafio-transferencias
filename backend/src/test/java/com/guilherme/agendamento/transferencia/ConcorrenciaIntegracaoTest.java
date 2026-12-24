package com.guilherme.agendamento.transferencia;

import com.guilherme.agendamento.shared.exception.RegraNegocioException;
import com.guilherme.agendamento.transferencia.application.usecase.AgendarTransferencia;
import com.guilherme.agendamento.transferencia.application.usecase.ConsultarSaldo;
import com.guilherme.agendamento.transferencia.domain.model.Conta;
import com.guilherme.agendamento.usuario.application.usecase.CadastrarUsuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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
    private Clock clock;

    @Test
    void naoDeveGastarOMesmoSaldoDuasVezes() throws Exception {
        Conta origem = novaConta("origem@example.com");
        Conta destino = novaConta("destino@example.com");
        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Boolean> primeira = executor.submit(() -> agendar(origem, destino, largada));
            Future<Boolean> segunda = executor.submit(() -> agendar(origem, destino, largada));
            largada.countDown();

            assertTrue(primeira.get() ^ segunda.get(), "Apenas uma das transferências deve ser aceita");
            assertTrue(consultarSaldo.executar(origem).signum() >= 0);
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean agendar(Conta origem, Conta destino, CountDownLatch largada) throws InterruptedException {
        largada.await();
        try {
            agendarTransferencia.executar(origem, destino,
                    new BigDecimal("6000.00"), LocalDate.now(clock).plusDays(5));
            return true;
        } catch (RegraNegocioException ex) {
            return false;
        }
    }

    private Conta novaConta(String email) {
        return new Conta(cadastrarUsuario.executar("Teste", email, "senha-de-teste").getUsuario().getConta());
    }
}