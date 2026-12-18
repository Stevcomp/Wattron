package com.wattron.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class ManutencaoForm {
    @NotNull @Positive
    private Long equipamentoId;
    @NotNull @Positive
    private Integer quantidade;
    @NotBlank @Size(max = 180)
    private String motivo;
    @Size(max = 5000)
    private String observacoes;
    @NotNull @FutureOrPresent
    private LocalDate inicio;
    @NotNull @FutureOrPresent
    private LocalDate previsaoFim;

    public Long getEquipamentoId() { return equipamentoId; }
    public void setEquipamentoId(Long equipamentoId) { this.equipamentoId = equipamentoId; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public LocalDate getInicio() { return inicio; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }
    public LocalDate getPrevisaoFim() { return previsaoFim; }
    public void setPrevisaoFim(LocalDate previsaoFim) { this.previsaoFim = previsaoFim; }
}
