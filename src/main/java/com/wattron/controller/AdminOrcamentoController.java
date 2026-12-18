package com.wattron.controller;

import com.wattron.model.StatusOrcamento;
import com.wattron.repository.OrcamentoRepository;
import com.wattron.service.ContratoService;
import com.wattron.service.OrcamentoIndisponivelException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminOrcamentoController {
    private final OrcamentoRepository orcamentos;
    private final ContratoService contratos;

    public AdminOrcamentoController(OrcamentoRepository orcamentos, ContratoService contratos) {
        this.orcamentos = orcamentos;
        this.contratos = contratos;
    }

    @GetMapping("/admin/orcamentos")
    public String listar(Model model) {
        model.addAttribute("orcamentos", orcamentos.findAllByStatusOrderByIdAsc(StatusOrcamento.PENDENTE));
        return "admin/orcamentos";
    }

    @PostMapping("/admin/orcamentos/{id}/aprovar")
    public String aprovar(@PathVariable Long id, Model model) {
        try {
            contratos.aprovarOrcamento(id);
            return "redirect:/admin/orcamentos?aprovado";
        } catch (OrcamentoIndisponivelException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("orcamentos", orcamentos.findAllByStatusOrderByIdAsc(StatusOrcamento.PENDENTE));
            return "admin/orcamentos";
        }
    }
}
