package com.wattron.controller;

import com.wattron.dto.EnderecoForm;
import com.wattron.model.Endereco;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EnderecoRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AreaClienteController {
    private final ClienteRepository clientes;
    private final EnderecoRepository enderecos;

    public AreaClienteController(ClienteRepository clientes, EnderecoRepository enderecos) {
        this.clientes = clientes;
        this.enderecos = enderecos;
    }

    @GetMapping("/cliente")
    public String inicio(Authentication autenticacao, Model model) {
        model.addAttribute("nome", autenticacao.getName());
        model.addAttribute("enderecos", enderecos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(autenticacao.getName()));
        return "cliente/inicio";
    }

    @GetMapping("/cliente/enderecos")
    public String enderecos(Authentication autenticacao, Model model) {
        prepararPaginaEnderecos(autenticacao, model);
        return "cliente/enderecos";
    }

    @PostMapping("/cliente/enderecos")
    public String salvarEndereco(@Valid @ModelAttribute("form") EnderecoForm form,
                                 BindingResult resultado, Authentication autenticacao, Model model) {
        if (resultado.hasErrors()) {
            prepararPaginaEnderecos(autenticacao, model);
            return "cliente/enderecos";
        }
        var cliente = clientes.findByUsuario_EmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new IllegalStateException("O perfil de cliente não está disponível."));
        enderecos.save(new Endereco(cliente, form.getApelido().trim(), form.getCep().trim(),
                form.getLogradouro().trim(), form.getNumero().trim(), blankToNull(form.getComplemento()),
                form.getBairro().trim(), form.getCidade().trim(), form.getEstado().trim().toUpperCase(java.util.Locale.ROOT)));
        return "redirect:/cliente/enderecos?salvo";
    }

    private void prepararPaginaEnderecos(Authentication autenticacao, Model model) {
        model.addAttribute("form", new EnderecoForm());
        model.addAttribute("enderecos", enderecos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(autenticacao.getName()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
