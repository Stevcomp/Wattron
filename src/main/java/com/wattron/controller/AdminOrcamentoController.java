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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.transaction.annotation.Transactional;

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

    @PostMapping("/admin/orcamentos/{id}/recusar")
    @Transactional
    public String recusar(@PathVariable Long id,
                          @RequestParam(required = false) String motivo,
                          Model model) {
        var orcamento = orcamentos.findByIdForUpdate(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        try {
            String justificativa = motivo == null || motivo.isBlank()
                    ? "Não aprovado pela equipe administrativa." : motivo.trim();
            if (justificativa.length() > 5000) throw new IllegalArgumentException("A justificativa deve ter até 5.000 caracteres.");
            orcamento.recusar(justificativa);
            return "redirect:/admin/orcamentos?recusado";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("orcamentos", orcamentos.findAllByStatusOrderByIdAsc(StatusOrcamento.PENDENTE));
            return "admin/orcamentos";
        }
    }
}
