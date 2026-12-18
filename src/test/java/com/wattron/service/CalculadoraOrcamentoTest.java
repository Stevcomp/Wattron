package com.wattron.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CalculadoraOrcamentoTest {
    private final CalculadoraOrcamento calculadora = new CalculadoraOrcamento(new FreteProperties("6.75"));

    @Test
    void contaAmbasAsDatasComoDiarias() {
        assertEquals(3, calculadora.calcularDiarias(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-03")));
    }

    @Test
    void cobraUmaDiariaParaRetiradaNoMesmoDia() {
        assertEquals(1, calculadora.calcularDiarias(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-01")));
    }

    @Test
    void usaTarifaHistoricaDeFrete() {
        assertEquals(new BigDecimal("67.50"), calculadora.calcularFrete(new BigDecimal("10")));
    }

    @Test
    void aplicaTarifaConfiguradaDiferenteDoValorPadrao() {
        var calculadoraConfigurada = new CalculadoraOrcamento(new FreteProperties("8.40"));
        assertEquals(new BigDecimal("105.00"), calculadoraConfigurada.calcularFrete(new BigDecimal("12.5")));
    }

    @Test
    void rejeitaDistanciaNegativaETarifaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularFrete(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularFrete(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new FreteProperties("abc"));
        assertThrows(IllegalArgumentException.class, () -> new FreteProperties("-2.00"));
    }

    @Test
    void calculaValorComQuantidadeEPeriodo() {
        assertEquals(new BigDecimal("240.00"), calculadora.calcularItem(new BigDecimal("40.00"), 2, 3));
    }

    @Test
    void rejeitaPeriodoInvertido() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularDiarias(
                LocalDate.parse("2026-03-02"), LocalDate.parse("2026-03-01")));
    }
}
