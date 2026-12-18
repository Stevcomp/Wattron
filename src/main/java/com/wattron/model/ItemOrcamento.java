package com.wattron.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_orcamento")
public class ItemOrcamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "orcamento_id", nullable = false)
    private Orcamento orcamento;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;
    @Column(name = "nome_snapshot", nullable = false, length = 140)
    private String nomeSnapshot;
    @Column(name = "marca_snapshot", nullable = false, length = 80)
    private String marcaSnapshot;
    @Column(name = "modelo_snapshot", nullable = false, length = 100)
    private String modeloSnapshot;
    @Column(nullable = false)
    private int quantidade;
    @Column(name = "valor_diaria_snapshot", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorDiariaSnapshot;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    protected ItemOrcamento() { }

    public ItemOrcamento(Equipamento equipamento, int quantidade, BigDecimal valorDiariaSnapshot, BigDecimal subtotal) {
        this.equipamento = equipamento;
        this.nomeSnapshot = equipamento.getNome();
        this.marcaSnapshot = equipamento.getMarca();
        this.modeloSnapshot = equipamento.getModelo();
        this.quantidade = quantidade;
        this.valorDiariaSnapshot = valorDiariaSnapshot;
        this.subtotal = subtotal;
    }

    void definirOrcamento(Orcamento orcamento) { this.orcamento = orcamento; }
    public Long getId() { return id; }
    public Equipamento getEquipamento() { return equipamento; }
    public String getNomeSnapshot() { return nomeSnapshot; }
    public String getMarcaSnapshot() { return marcaSnapshot; }
    public String getModeloSnapshot() { return modeloSnapshot; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getValorDiariaSnapshot() { return valorDiariaSnapshot; }
    public BigDecimal getSubtotal() { return subtotal; }
}
