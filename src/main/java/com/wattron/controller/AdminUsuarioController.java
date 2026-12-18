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
    public String listar(@RequestParam(required = false) String busca,
                         @RequestParam(required = false) Boolean ativo,
                         Authentication autenticacao, Model model) {
        var termo = busca == null ? "" : busca.trim().toLowerCase(java.util.Locale.ROOT);
        model.addAttribute("usuarios", usuarios.listar().stream()
                .filter(u -> termo.isEmpty() || (u.getNome() + " " + u.getEmail()).toLowerCase(java.util.Locale.ROOT).contains(termo))
                .filter(u -> ativo == null || u.isAtivo() == ativo)
                .toList());
        model.addAttribute("perfis", Perfil.values());
        model.addAttribute("emailAtual", autenticacao.getName());
        model.addAttribute("busca", busca);
        model.addAttribute("ativo", ativo);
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
