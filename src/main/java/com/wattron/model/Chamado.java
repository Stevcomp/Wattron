package com.wattron.model;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chamados")
public class Chamado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id")
    private Equipamento equipamento;
    @Column(nullable = false, length = 120)
    private String assunto;
    @Column(nullable = false, columnDefinition = "text")
    private String descricao;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusChamado status = StatusChamado.ABERTO;
    @OneToMany(mappedBy = "chamado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespostaChamado> respostas = new ArrayList<>();

    protected Chamado() { }

    public Chamado(Cliente cliente, Equipamento equipamento, String assunto, String descricao) {
        this.cliente = cliente;
        this.equipamento = equipamento;
        this.assunto = assunto;
        this.descricao = descricao;
    }

    public void adicionarResposta(RespostaChamado resposta) {
        respostas.add(resposta);
        resposta.definirChamado(this);
    }

    public void iniciarAtendimento() {
        if (status != StatusChamado.ENCERRADO) status = StatusChamado.EM_ATENDIMENTO;
    }

    public void marcarRespondido() {
        if (status != StatusChamado.ENCERRADO) status = StatusChamado.RESPONDIDO;
    }

    public void encerrar() { status = StatusChamado.ENCERRADO; }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Equipamento getEquipamento() { return equipamento; }
    public String getAssunto() { return assunto; }
    public String getDescricao() { return descricao; }
    public StatusChamado getStatus() { return status; }
    public List<RespostaChamado> getRespostas() { return List.copyOf(respostas); }
}
