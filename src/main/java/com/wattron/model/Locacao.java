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
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFimPrevista() { return dataFimPrevista; }
    public StatusLocacao getStatus() { return status; }
}
