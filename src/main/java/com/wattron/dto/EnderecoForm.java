package com.wattron.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class EnderecoForm {
    @NotBlank @Size(max = 60) private String apelido;
    @NotBlank @Pattern(regexp = "[0-9]{5}-?[0-9]{3}", message = "Informe um CEP válido.") private String cep;
    @NotBlank @Size(max = 160) private String logradouro;
    @NotBlank @Size(max = 20) private String numero;
    @Size(max = 100) private String complemento;
    @NotBlank @Size(max = 100) private String bairro;
    @NotBlank @Size(max = 100) private String cidade;
    @NotBlank @Pattern(regexp = "[A-Za-z]{2}", message = "Use a sigla de duas letras.") private String estado;

    public String getApelido() { return apelido; }
    public void setApelido(String apelido) { this.apelido = apelido; }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
