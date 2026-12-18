package com.wattron.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "manutencoes")
public class Manutencao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;
    @Column(nullable = false)
    private int quantidade;
    @Column(nullable = false, length = 180)
    private String motivo;
    @Column(columnDefinition = "text")
    private String observacoes;
    @Column(nullable = false)
    private LocalDate inicio;
    @Column(name = "previsao_fim", nullable = false)
    private LocalDate previsaoFim;
    @Column(name = "concluida_em")
    private LocalDate concluidaEm;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusManutencao status = StatusManutencao.AGENDADA;

    protected Manutencao() { }

    public Manutencao(Equipamento equipamento, int quantidade, String motivo, String observacoes,
                      LocalDate inicio, LocalDate previsaoFim) {
        this.equipamento = equipamento;
        this.quantidade = quantidade;
        this.motivo = motivo;
        this.observacoes = observacoes;
        this.inicio = inicio;
        this.previsaoFim = previsaoFim;
    }

    public Long getId() { return id; }
    public Equipamento getEquipamento() { return equipamento; }
    public int getQuantidade() { return quantidade; }
    public String getMotivo() { return motivo; }
    public String getObservacoes() { return observacoes; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getPrevisaoFim() { return previsaoFim; }
    public LocalDate getConcluidaEm() { return concluidaEm; }
    public StatusManutencao getStatus() { return status; }

    public void iniciar(LocalDate hoje) {
        if (status != StatusManutencao.AGENDADA) throw new IllegalStateException("Somente manutenções agendadas podem ser iniciadas.");
        if (inicio.isAfter(hoje)) throw new IllegalStateException("A manutenção só pode ser iniciada na data agendada.");
        status = StatusManutencao.EM_ANDAMENTO;
    }

    public void concluir(LocalDate data) {
        if (status != StatusManutencao.EM_ANDAMENTO) throw new IllegalStateException("Inicie a manutenção antes de concluí-la.");
        status = StatusManutencao.CONCLUIDA;
        concluidaEm = data;
    }

    public void cancelar() {
        if (status != StatusManutencao.AGENDADA) throw new IllegalStateException("Só é possível cancelar uma manutenção agendada.");
        status = StatusManutencao.CANCELADA;
    }
}
