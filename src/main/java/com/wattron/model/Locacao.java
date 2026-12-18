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
@Table(name = "locacoes")
public class Locacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "contrato_id", nullable = false)
    private Contrato contrato;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "item_orcamento_id", nullable = false, unique = true)
    private ItemOrcamento itemOrcamento;
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;
    @Column(name = "data_fim_prevista", nullable = false)
    private LocalDate dataFimPrevista;
    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;
    @Column(name="condicao_devolucao", length=30)
    private String condicaoDevolucao;
    @Column(name="observacoes_devolucao", columnDefinition="text")
    private String observacoesDevolucao;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusLocacao status = StatusLocacao.AGENDADA;

    protected Locacao() { }

    public Locacao(ItemOrcamento item, LocalDate inicio, LocalDate fim) {
        this.itemOrcamento = item;
        this.dataInicio = inicio;
        this.dataFimPrevista = fim;
    }

    void definirContrato(Contrato contrato) { this.contrato = contrato; }
    public Long getId() { return id; }
    public ItemOrcamento getItemOrcamento() { return itemOrcamento; }
    public Contrato getContrato() { return contrato; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFimPrevista() { return dataFimPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public StatusLocacao getStatus() { return status; }
    public String getCondicaoDevolucao(){return condicaoDevolucao;}
    public String getObservacoesDevolucao(){return observacoesDevolucao;}
    public void solicitarDevolucao() {
        if (status != StatusLocacao.EM_ANDAMENTO && status != StatusLocacao.ATRASADA)
            throw new IllegalStateException("Somente locações em andamento podem solicitar devolução.");
        status = StatusLocacao.DEVOLUCAO_SOLICITADA;
    }

    void iniciar(LocalDate hoje) {
        if (status != StatusLocacao.AGENDADA) throw new IllegalStateException("Somente locações agendadas podem ser iniciadas.");
        if (dataInicio.isAfter(hoje)) throw new IllegalStateException("A locação só pode iniciar na data prevista.");
        status = StatusLocacao.EM_ANDAMENTO;
    }

    void marcarAtrasada(LocalDate hoje) {
        if (status != StatusLocacao.EM_ANDAMENTO || !dataFimPrevista.isBefore(hoje)) {
            throw new IllegalStateException("A locação ainda não ultrapassou a data prevista de devolução.");
        }
        status = StatusLocacao.ATRASADA;
    }

    void devolver(LocalDate data, String condicao, String observacoes) {
        if (status != StatusLocacao.DEVOLUCAO_SOLICITADA) {
            throw new IllegalStateException("Somente uma locação em andamento pode ser devolvida.");
        }
        if (data.isBefore(dataInicio)) throw new IllegalArgumentException("A devolução não pode anteceder o início da locação.");
        status = StatusLocacao.ENCERRADA;
        dataDevolucao = data;
        condicaoDevolucao=condicao;
        observacoesDevolucao=observacoes;
    }

    void cancelar() {
        if (status != StatusLocacao.AGENDADA) throw new IllegalStateException("Somente locações agendadas podem ser canceladas.");
        status = StatusLocacao.CANCELADA;
    }
}
