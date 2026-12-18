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
@Table(name = "enderecos")
public class Endereco {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @Column(nullable = false, length = 60)
    private String apelido;
    @Column(nullable = false, length = 9)
    private String cep;
    @Column(nullable = false, length = 160)
    private String logradouro;
    @Column(nullable = false, length = 20)
    private String numero;
    @Column(length = 100)
    private String complemento;
    @Column(nullable = false, length = 100)
    private String bairro;
    @Column(nullable = false, length = 100)
    private String cidade;
    @Column(nullable = false, length = 2)
    private String estado;

    protected Endereco() { }

    public Endereco(Cliente cliente, String apelido, String cep, String logradouro, String numero,
                    String complemento, String bairro, String cidade, String estado) {
        this.cliente = cliente;
        this.apelido = apelido;
        this.cep = cep;
        this.logradouro = logradouro;
        this.numero = numero;
        this.complemento = complemento;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public String getApelido() { return apelido; }
    public String getCep() { return cep; }
    public String getLogradouro() { return logradouro; }
    public String getNumero() { return numero; }
    public String getComplemento() { return complemento; }
    public String getBairro() { return bairro; }
    public String getCidade() { return cidade; }
    public String getEstado() { return estado; }
    public void atualizar(String apelido,String cep,String logradouro,String numero,String complemento,String bairro,String cidade,String estado){
        this.apelido=apelido;this.cep=cep;this.logradouro=logradouro;this.numero=numero;this.complemento=complemento;this.bairro=bairro;this.cidade=cidade;this.estado=estado;
    }
}
