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

@Entity
@Table(name = "respostas_chamado")
public class RespostaChamado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "chamado_id", nullable = false)
    private Chamado chamado;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;
    @Column(nullable = false, columnDefinition = "text")
    private String mensagem;

    protected RespostaChamado() { }

    public RespostaChamado(Usuario autor, String mensagem) {
        this.autor = autor;
        this.mensagem = mensagem;
    }

    void definirChamado(Chamado chamado) { this.chamado = chamado; }
    public Long getId() { return id; }
    public Usuario getAutor() { return autor; }
    public String getMensagem() { return mensagem; }
}
