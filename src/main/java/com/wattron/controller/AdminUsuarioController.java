package com.wattron.controller;

import com.wattron.model.Perfil;
import com.wattron.service.AdminUsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminUsuarioController {
    private final AdminUsuarioService usuarios;

    public AdminUsuarioController(AdminUsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/admin/usuarios")
    public String listar(Authentication autenticacao, Model model) {
        model.addAttribute("usuarios", usuarios.listar());
        model.addAttribute("perfis", Perfil.values());
        model.addAttribute("emailAtual", autenticacao.getName());
        return "admin/usuarios";
    }

    @PostMapping("/admin/usuarios/{id}/status")
    public String alterarStatus(@PathVariable Long id, Authentication autenticacao, RedirectAttributes redirect) {
        return executar(redirect, () -> usuarios.alterarStatus(id, autenticacao.getName()));
    }

    @PostMapping("/admin/usuarios/{id}/perfil")
    public String alterarPerfil(@PathVariable Long id, @RequestParam Perfil perfil,
                                Authentication autenticacao, RedirectAttributes redirect) {
        return executar(redirect, () -> usuarios.alterarPerfil(id, perfil, autenticacao.getName()));
    }

    private String executar(RedirectAttributes redirect, Runnable acao) {
        try {
            acao.run();
            redirect.addFlashAttribute("sucesso", "Conta atualizada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
