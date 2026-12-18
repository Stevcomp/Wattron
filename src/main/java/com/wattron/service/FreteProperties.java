package com.wattron.service;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Fonte única da tarifa usada no cálculo e no registro histórico do orçamento. */
@Component
public class FreteProperties {
    private final BigDecimal tarifaPorKm;

    public FreteProperties(@Value("${WATTRON_FREIGHT_PER_KM:6.75}") String tarifaPorKm) {
        try {
            this.tarifaPorKm = new BigDecimal(tarifaPorKm).setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException | NullPointerException exception) {
            throw new IllegalArgumentException("A tarifa de frete por quilômetro deve ser um número válido.", exception);
        }
        if (this.tarifaPorKm.signum() <= 0) {
            throw new IllegalArgumentException("A tarifa de frete por quilômetro deve ser maior que zero.");
        }
    }

    public BigDecimal getTarifaPorKm() {
        return tarifaPorKm;
    }
}
