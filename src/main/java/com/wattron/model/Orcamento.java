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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orcamentos")
public class Orcamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String numero;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "endereco_id", nullable = false)
    private Endereco endereco;
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;
    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;
    @Column(name = "dias_cobrados", nullable = false)
    private int diasCobrados;
    @Column(name = "distancia_km", nullable = false, precision = 10, scale = 2)
    private BigDecimal distanciaKm;
    @Column(name = "tarifa_frete_km", nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifaFreteKm;
    @Column(name = "valor_frete", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorFrete;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOrcamento status = StatusOrcamento.PENDENTE;
    @Column(columnDefinition = "text")
    private String justificativa;
    @Column(name = "reserva_expira_em")
    private LocalDateTime reservaExpiraEm;
    @OneToMany(mappedBy = "orcamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemOrcamento> itens = new ArrayList<>();

    protected Orcamento() { }

    public Orcamento(String numero, Cliente cliente, Endereco endereco, LocalDate dataInicio, LocalDate dataFim,
                     int diasCobrados, BigDecimal subtotal, BigDecimal valorFrete,
                     BigDecimal distanciaKm, BigDecimal tarifaFreteKm, LocalDateTime reservaExpiraEm) {
        this.numero = numero;
        this.cliente = cliente;
        this.endereco = endereco;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.diasCobrados = diasCobrados;
        this.subtotal = subtotal;
        this.valorFrete = valorFrete;
        this.total = subtotal.add(valorFrete);
        this.distanciaKm = distanciaKm;
        this.tarifaFreteKm = tarifaFreteKm;
        this.reservaExpiraEm = reservaExpiraEm;
    }

    public void adicionarItem(ItemOrcamento item) {
        itens.add(item);
        item.definirOrcamento(this);
    }

    public void aprovar() {
        if (status != StatusOrcamento.PENDENTE) throw new IllegalStateException("Apenas orçamentos pendentes podem ser aprovados.");
        status = StatusOrcamento.APROVADO;
    }

    public void recusar(String motivo) {
        if (status != StatusOrcamento.PENDENTE) throw new IllegalStateException("Apenas orçamentos pendentes podem ser recusados.");
        status = StatusOrcamento.RECUSADO;
        justificativa = motivo;
        reservaExpiraEm = null;
    }

    public void cancelar() {
        if (status != StatusOrcamento.PENDENTE) throw new IllegalStateException("Somente orçamentos pendentes podem ser cancelados.");
        status=StatusOrcamento.CANCELADO; reservaExpiraEm=null;
    }
    public void expirar(LocalDateTime agora) {
        if(status==StatusOrcamento.PENDENTE && reservaExpiraEm!=null && !reservaExpiraEm.isAfter(agora)) {
            status=StatusOrcamento.EXPIRADO; reservaExpiraEm=null;
        }
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public Cliente getCliente() { return cliente; }
    public Endereco getEndereco() { return endereco; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public int getDiasCobrados() { return diasCobrados; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getValorFrete() { return valorFrete; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getTarifaFreteKm() { return tarifaFreteKm; }
    public StatusOrcamento getStatus() { return status; }
    public LocalDateTime getReservaExpiraEm() { return reservaExpiraEm; }
    public List<ItemOrcamento> getItens() { return List.copyOf(itens); }
}
