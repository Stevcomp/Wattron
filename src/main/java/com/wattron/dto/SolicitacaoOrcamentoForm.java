package com.wattron.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public class SolicitacaoOrcamentoForm {
    @NotNull @Positive private Long equipamentoId;
    @NotNull @Positive private Long enderecoId;
    @NotNull @FutureOrPresent private LocalDate dataInicio;
    @NotNull private LocalDate dataFim;
    @NotNull @Positive private Integer quantidade;
    private boolean entrega;
    private java.math.BigDecimal distanciaKm;

    public Long getEquipamentoId() { return equipamentoId; }
    public void setEquipamentoId(Long equipamentoId) { this.equipamentoId = equipamentoId; }
    public Long getEnderecoId() { return enderecoId; }
    public void setEnderecoId(Long enderecoId) { this.enderecoId = enderecoId; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public boolean isEntrega() { return entrega; }
    public void setEntrega(boolean entrega) { this.entrega = entrega; }
    public java.math.BigDecimal getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(java.math.BigDecimal distanciaKm) { this.distanciaKm = distanciaKm; }
}
