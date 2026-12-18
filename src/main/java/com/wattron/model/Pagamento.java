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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamentos")
public class Pagamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "contrato_id", nullable = false)
    private Contrato contrato;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private MetodoPagamento metodo;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPagamento status = StatusPagamento.CONFIRMADO;
    @Column(nullable = false, unique = true, length = 40)
    private String referencia;
    @Column(name = "confirmado_em")
    private LocalDateTime confirmadoEm;

    protected Pagamento() { }

    public Pagamento(Contrato contrato, MetodoPagamento metodo, BigDecimal valor, String referencia, LocalDateTime confirmadoEm) {
        this.contrato = contrato;
        this.metodo = metodo;
        this.valor = valor;
        this.referencia = referencia;
        this.confirmadoEm = confirmadoEm;
    }

    public Long getId() { return id; }
    public Contrato getContrato() { return contrato; }
    public MetodoPagamento getMetodo() { return metodo; }
    public BigDecimal getValor() { return valor; }
    public StatusPagamento getStatus() { return status; }
    public String getReferencia() { return referencia; }
    public LocalDateTime getConfirmadoEm() { return confirmadoEm; }

    public void estornar() {
        if (status != StatusPagamento.CONFIRMADO) throw new IllegalStateException("Somente pagamentos confirmados podem ser estornados.");
        status = StatusPagamento.ESTORNADO;
    }
}
