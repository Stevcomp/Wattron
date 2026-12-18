package com.wattron.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class EquipamentoForm {
    @NotNull @Positive
    private Long categoriaId;
    @NotBlank @Size(max = 140)
    private String nome;
    @NotBlank @Size(max = 80)
    private String marca;
    @NotBlank @Size(max = 100)
    private String modelo;
    @NotBlank @Size(max = 10000)
    private String descricao;
    @Size(max = 500)
    @Pattern(regexp = "(?i)^(?:$|https?://\\S+|/images/[A-Za-z0-9._/-]+)$", message = "Use um endereço HTTPS ou caminho /images/.")
    private String imagemUrl;
    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2)
    private BigDecimal valorDiaria;
    @NotNull @PositiveOrZero
    private Integer quantidadeTotal;

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(BigDecimal valorDiaria) { this.valorDiaria = valorDiaria; }
    public Integer getQuantidadeTotal() { return quantidadeTotal; }
    public void setQuantidadeTotal(Integer quantidadeTotal) { this.quantidadeTotal = quantidadeTotal; }
}
