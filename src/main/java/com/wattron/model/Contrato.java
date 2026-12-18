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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contratos")
public class Contrato {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String numero;
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "orcamento_id", nullable = false, unique = true)
    private Orcamento orcamento;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusContrato status = StatusContrato.AGENDADO;
    @Column(name = "encerrado_em")
    private LocalDateTime encerradoEm;
    @OneToMany(mappedBy = "contrato", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Locacao> locacoes = new ArrayList<>();

    protected Contrato() { }

    public Contrato(String numero, Orcamento orcamento) {
        this.numero = numero;
        this.orcamento = orcamento;
    }

    public void adicionarLocacao(Locacao locacao) {
        locacoes.add(locacao);
        locacao.definirContrato(this);
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public Orcamento getOrcamento() { return orcamento; }
    public StatusContrato getStatus() { return status; }
    public List<Locacao> getLocacoes() { return List.copyOf(locacoes); }
}
