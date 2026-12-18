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
import jakarta.persistence.Version;
import java.math.BigDecimal;

@Entity
@Table(name = "equipamentos")
public class Equipamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
    @Column(nullable = false, length = 140)
    private String nome;
    @Column(nullable = false, length = 80)
    private String marca;
    @Column(nullable = false, length = 100)
    private String modelo;
    @Column(nullable = false, columnDefinition = "text")
    private String descricao;
    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;
    @Column(name = "valor_diaria", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorDiaria;
    @Column(name = "quantidade_total", nullable = false)
    private int quantidadeTotal;
    @Column(nullable = false)
    private boolean ativo = true;
    @Version
    private long versao;

    protected Equipamento() { }
    public Equipamento(Categoria categoria, String nome, String marca, String modelo,
                       String descricao, BigDecimal valorDiaria, int quantidadeTotal) {
        this.categoria = categoria;
        this.nome = nome;
        this.marca = marca;
        this.modelo = modelo;
        this.descricao = descricao;
        this.valorDiaria = valorDiaria;
        this.quantidadeTotal = quantidadeTotal;
    }
    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public String getNome() { return nome; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public String getDescricao() { return descricao; }
    public String getImagemUrl() { return imagemUrl; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public int getQuantidadeTotal() { return quantidadeTotal; }
    public boolean isAtivo() { return ativo; }
    public long getVersao() { return versao; }

    public void definirImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }

    public void atualizar(Categoria categoria, String nome, String marca, String modelo,
                          String descricao, String imagemUrl, BigDecimal valorDiaria, int quantidadeTotal) {
        this.categoria = categoria;
        this.nome = nome;
        this.marca = marca;
        this.modelo = modelo;
        this.descricao = descricao;
        this.imagemUrl = imagemUrl;
        this.valorDiaria = valorDiaria;
        this.quantidadeTotal = quantidadeTotal;
    }

    public void definirAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
