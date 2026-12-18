package com.wattron.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categorias")
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String nome;
    @Column(nullable = false, unique = true, length = 90)
    private String slug;
    @Column(length = 500)
    private String descricao;
    @Column(nullable = false)
    private boolean ativa = true;

    protected Categoria() { }
    public Categoria(String nome, String slug, String descricao) {
        this.nome = nome;
        this.slug = slug;
        this.descricao = descricao;
    }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getSlug() { return slug; }
    public String getDescricao() { return descricao; }
    public boolean isAtiva() { return ativa; }

    public void atualizar(String nome, String slug, String descricao) {
        this.nome = nome;
        this.slug = slug;
        this.descricao = descricao;
    }

    public void definirAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
