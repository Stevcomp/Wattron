package com.wattron.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class EnderecoFormTest {
    @Test
    void aceitaCepComOuSemHifenEEstadoEmDuasLetras() {
        var form = formulario("01001-000", "SP");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(form).isEmpty());
        }
    }

    @Test
    void rejeitaCepInvalidoEEstadoComMaisDeDuasLetras() {
        var form = formulario("123", "Sao Paulo");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var erros = factory.getValidator().validate(form);
            assertTrue(erros.stream().anyMatch(erro -> erro.getPropertyPath().toString().equals("cep")));
            assertTrue(erros.stream().anyMatch(erro -> erro.getPropertyPath().toString().equals("estado")));
        }
    }

    private EnderecoForm formulario(String cep, String estado) {
        var form = new EnderecoForm();
        form.setApelido("Principal");
        form.setCep(cep);
        form.setLogradouro("Rua das Flores");
        form.setNumero("10");
        form.setBairro("Centro");
        form.setCidade("São Paulo");
        form.setEstado(estado);
        return form;
    }
}
