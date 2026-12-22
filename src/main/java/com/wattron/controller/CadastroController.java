package com.wattron.controller;

import com.wattron.dto.CadastroClienteForm;
import com.wattron.service.CadastroClienteService;
import com.wattron.service.EmailJaCadastradoException;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CadastroController {
    private final CadastroClienteService cadastro;

    public CadastroController(CadastroClienteService cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping("/cadastro")
    public String formulario(Model model, org.springframework.security.core.Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) return destino(authentication);
        model.addAttribute("form", new CadastroClienteForm());
        return "public/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("form") CadastroClienteForm form,
                            BindingResult resultado, Model model) {
        if (form.getSenha() != null && form.getSenha().getBytes(StandardCharsets.UTF_8).length > 72) {
            resultado.rejectValue("senha", "senha.bcrypt.tamanho", "A senha deve ocupar no máximo 72 bytes em UTF-8.");
        }
        if (resultado.hasErrors()) return "public/cadastro";
        try {
            cadastro.cadastrar(form);
            return "redirect:/login?cadastro";
        } catch (EmailJaCadastradoException e) {
            model.addAttribute("emailDuplicado", e.getMessage());
            return "public/cadastro";
        }
    }

    @GetMapping("/login")
    public String login(org.springframework.security.core.Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) return destino(authentication);
        return "public/login";
    }

    private String destino(org.springframework.security.core.Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"))
                ? "redirect:/admin" : "redirect:/cliente";
    }
}
