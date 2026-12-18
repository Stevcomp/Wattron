package com.wattron.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;

@Service
public class CalculadoraOrcamento {
    private static final BigDecimal TARIFA_FRETE_POR_KM = new BigDecimal("6.75");

    /** Conta os dias inicial e final como diárias e cobra ao menos uma diária. */
    public int calcularDiarias(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new IllegalArgumentException("Informe um período válido.");
        }
        return Math.max(1, Math.toIntExact(ChronoUnit.DAYS.between(inicio, fim) + 1));
    }

    public BigDecimal calcularFrete(BigDecimal distanciaKm) {
        if (distanciaKm == null || distanciaKm.signum() < 0) {
            throw new IllegalArgumentException("A distância não pode ser negativa.");
        }
        return distanciaKm.multiply(TARIFA_FRETE_POR_KM).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularItem(BigDecimal diaria, int quantidade, int diarias) {
        if (diaria == null || diaria.signum() < 0 || quantidade < 1 || diarias < 1) {
            throw new IllegalArgumentException("Preço, quantidade ou período inválido.");
        }
        return diaria.multiply(BigDecimal.valueOf(quantidade))
                .multiply(BigDecimal.valueOf(diarias)).setScale(2, RoundingMode.HALF_UP);
    }
}
