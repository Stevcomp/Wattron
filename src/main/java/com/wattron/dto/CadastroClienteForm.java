package com.wattron.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CadastroClienteForm {
    @NotBlank @Size(max = 120)
    private String nome;
    @NotBlank @Email @Size(max = 254)
    private String email;
    @NotBlank @Size(min = 10, max = 72)
    private String senha;
    @Size(max = 18)
    private String documento;
    @Size(max = 25)
    private String telefone;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
}
