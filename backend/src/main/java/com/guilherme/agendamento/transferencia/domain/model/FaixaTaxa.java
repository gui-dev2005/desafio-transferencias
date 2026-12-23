package com.guilherme.agendamento.transferencia.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Optional;

public enum FaixaTaxa {
    MESMO_DIA(0, 0, "3.00", "2.5"),
    ATE_10_DIAS(1, 10, "12.00", "0.0"),
    ATE_20_DIAS(11, 20, "0.00", "8.2"),
    ATE_30_DIAS(21, 30, "0.00", "6.9"),
    ATE_40_DIAS(31, 40, "0.00", "4.7"),
    ATE_50_DIAS(41, 50, "0.00", "1.7");

    private static final BigDecimal CEM = new BigDecimal("100");

    private final int diaInicial;
    private final int diaFinal;
    private final BigDecimal taxaFixa;
    private final BigDecimal percentual;

    FaixaTaxa(int diaInicial, int diaFinal, String taxaFixa, String percentual) {
        this.diaInicial = diaInicial;
        this.diaFinal = diaFinal;
        this.taxaFixa = new BigDecimal(taxaFixa);
        this.percentual = new BigDecimal(percentual);
    }

    public static Optional<FaixaTaxa> para(long dias) {
        return Arrays.stream(values())
                .filter(faixa -> dias >= faixa.diaInicial && dias <= faixa.diaFinal)
                .findFirst();
    }

    public BigDecimal calcular(BigDecimal valor) {
        return valor.multiply(percentual)
                .divide(CEM, 2, RoundingMode.HALF_EVEN)
                .add(taxaFixa);
    }
}