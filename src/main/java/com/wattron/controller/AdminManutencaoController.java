package com.wattron.controller;

import com.wattron.dto.ManutencaoForm;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.service.AdminManutencaoService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminManutencaoController {
    private final AdminManutencaoService manutencoes;
    private final EquipamentoRepository equipamentos;

    public AdminManutencaoController(AdminManutencaoService manutencoes, EquipamentoRepository equipamentos) {
        this.manutencoes = manutencoes;
        this.equipamentos = equipamentos;
    }

    @GetMapping("/admin/manutencoes")
    public String listar(@org.springframework.web.bind.annotation.RequestParam(required=false) Long equipamentoId, Model model) {
        model.addAttribute("manutencoes", equipamentoId==null?manutencoes.listar():manutencoes.listarPorEquipamento(equipamentoId));
        model.addAttribute("equipamentos",equipamentos.findAllByOrderByNomeAsc());
        model.addAttribute("equipamentoSelecionado",equipamentoId);
        return "admin/manutencoes";
    }

    @GetMapping("/admin/manutencoes/nova")
    public String nova(Model model) {
        prepararFormulario(model, new ManutencaoForm());
        return "admin/manutencao-formulario";
    }

    @PostMapping("/admin/manutencoes")
    public String agendar(@Valid @ModelAttribute("form") ManutencaoForm form, BindingResult resultado, Model model) {
        if (resultado.hasErrors()) return prepararErro(form, model, null);
        try {
            manutencoes.agendar(form);
            return "redirect:/admin/manutencoes?agendada";
        } catch (IllegalArgumentException e) {
            return prepararErro(form, model, e.getMessage());
        }
    }

    @PostMapping("/admin/manutencoes/{id}/iniciar")
    public String iniciar(@PathVariable Long id, RedirectAttributes redirect) {
        return executar(id, redirect, "Manutenção iniciada.", manutencoes::iniciar);
    }

    @PostMapping("/admin/manutencoes/{id}/concluir")
    public String concluir(@PathVariable Long id, RedirectAttributes redirect) {
        return executar(id, redirect, "Manutenção concluída e unidades liberadas.", manutencoes::concluir);
    }

    @PostMapping("/admin/manutencoes/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        return executar(id, redirect, "Agendamento de manutenção cancelado.", manutencoes::cancelar);
    }

    private String executar(Long id, RedirectAttributes redirect, String sucesso, AcaoManutencao acao) {
        try {
            acao.executar(id);
            redirect.addFlashAttribute("sucesso", sucesso);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/manutencoes";
    }

    private String prepararErro(ManutencaoForm form, Model model, String erro) {
        if (erro != null) model.addAttribute("erro", erro);
        prepararFormulario(model, form);
        return "admin/manutencao-formulario";
    }

    private void prepararFormulario(Model model, ManutencaoForm form) {
        model.addAttribute("form", form);
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("equipamentos", equipamentos.findAllByOrderByNomeAsc());
    }

    @FunctionalInterface
    private interface AcaoManutencao {
        Object executar(Long id);
    }
}
