package com.wattron.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id
    private Long usuarioId;

    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(length = 18, unique = true)
    private String documento;

    @Column(length = 25)
    private String telefone;

    protected Cliente() { }

    public Cliente(Usuario usuario, String documento, String telefone) {
        this.usuario = usuario;
        this.documento = documento;
        this.telefone = telefone;
    }

    public Long getUsuarioId() { return usuarioId; }
    public Usuario getUsuario() { return usuario; }
    public String getDocumento() { return documento; }
    public String getTelefone() { return telefone; }
}
