package com.wattron.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PerfilForm {
    @NotBlank @Size(max=120) private String nome;
    @NotBlank @Email @Size(max=254) private String email;
    private String senhaAtual;
    @Size(min=10,max=72) private String novaSenha;
    public String getNome(){return nome;} public void setNome(String v){nome=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getSenhaAtual(){return senhaAtual;} public void setSenhaAtual(String v){senhaAtual=v;}
    public String getNovaSenha(){return novaSenha;} public void setNovaSenha(String v){novaSenha=v;}
}
