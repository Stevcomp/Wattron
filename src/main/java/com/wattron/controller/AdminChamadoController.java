package com.wattron.controller;

import com.wattron.dto.RespostaChamadoForm;
import com.wattron.repository.ChamadoRepository;
import com.wattron.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminChamadoController {
    private final ChamadoRepository chamados;
    private final ChamadoService service;

    public AdminChamadoController(ChamadoRepository chamados, ChamadoService service) {
        this.chamados = chamados;
        this.service = service;
    }

    @GetMapping("/admin/chamados")
    public String listar(Model model) {
        model.addAttribute("chamados", chamados.findAllByOrderByIdDesc());
        return "admin/chamados";
    }

    @GetMapping("/admin/chamados/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        prepararDetalhe(id, model, new RespostaChamadoForm());
        return "admin/chamado-detalhe";
    }

    @PostMapping("/admin/chamados/{id}/respostas")
    public String responder(@PathVariable Long id, @Valid @ModelAttribute("form") RespostaChamadoForm form,
                            BindingResult resultado, Authentication autenticacao, Model model) {
        if (resultado.hasErrors()) {
            prepararDetalhe(id, model, form);
            return "admin/chamado-detalhe";
        }
        service.responderAdministrador(id, autenticacao.getName(), form.getMensagem());
        return "redirect:/admin/chamados/" + id + "?resposta";
    }

    @PostMapping("/admin/chamados/{id}/atender")
    public String atender(@PathVariable Long id) {
        service.iniciarAtendimento(id);
        return "redirect:/admin/chamados/" + id;
    }

    @PostMapping("/admin/chamados/{id}/encerrar")
    public String encerrar(@PathVariable Long id) {
        service.encerrar(id);
        return "redirect:/admin/chamados/" + id;
    }

    private void prepararDetalhe(Long id, Model model, RespostaChamadoForm form) {
        var chamado = chamados.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("chamado", chamado);
        model.addAttribute("form", form);
    }
}
