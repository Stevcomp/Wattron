package com.wattron.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RespostaChamadoForm {
    @NotBlank @Size(max = 5000)
    private String mensagem;

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
}
