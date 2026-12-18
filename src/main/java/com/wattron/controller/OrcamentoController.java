package com.wattron.controller;

import com.wattron.dto.SolicitacaoOrcamentoForm;
import com.wattron.repository.EnderecoRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.OrcamentoRepository;
import com.wattron.service.OrcamentoIndisponivelException;
import com.wattron.service.SolicitacaoOrcamentoService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OrcamentoController {
    private final EquipamentoRepository equipamentos;
    private final EnderecoRepository enderecos;
    private final OrcamentoRepository orcamentos;
    private final SolicitacaoOrcamentoService solicitacoes;

    public OrcamentoController(EquipamentoRepository equipamentos, EnderecoRepository enderecos,
                               OrcamentoRepository orcamentos, SolicitacaoOrcamentoService solicitacoes) {
        this.equipamentos = equipamentos;
        this.enderecos = enderecos;
        this.orcamentos = orcamentos;
        this.solicitacoes = solicitacoes;
    }

    @GetMapping("/orcamentos")
    public String listar(Authentication autenticacao, Model model) {
        model.addAttribute("orcamentos", orcamentos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc(autenticacao.getName()));
        return "cliente/orcamentos";
    }

    @GetMapping("/orcamentos/novo/{equipamentoId}")
    public String novo(@PathVariable Long equipamentoId, Authentication autenticacao, Model model) {
        var equipamento = equipamentos.findByIdAndAtivoTrue(equipamentoId).orElse(null);
        if (equipamento == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(equipamentoId);
        form.setQuantidade(1);
        form.setDataInicio(LocalDate.now());
        form.setDataFim(LocalDate.now());
        prepararFormulario(autenticacao, model, equipamento, form);
        return "cliente/orcamento-formulario";
    }

    @PostMapping("/orcamentos")
    public String criar(@Valid @ModelAttribute("form") SolicitacaoOrcamentoForm form,
                        BindingResult resultado, Authentication autenticacao, Model model) {
        var equipamento = form.getEquipamentoId() == null ? null : equipamentos.findByIdAndAtivoTrue(form.getEquipamentoId()).orElse(null);
        if (equipamento == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        if (form.getDataInicio() != null && form.getDataFim() != null && form.getDataFim().isBefore(form.getDataInicio())) {
            resultado.rejectValue("dataFim", "periodo.invalido", "A data final deve ser igual ou posterior à inicial.");
        }
        if (resultado.hasErrors()) {
            prepararFormulario(autenticacao, model, equipamento, form);
            return "cliente/orcamento-formulario";
        }
        try {
            var orcamento = solicitacoes.solicitar(autenticacao.getName(), form);
            return "redirect:/orcamentos/" + orcamento.getId();
        } catch (OrcamentoIndisponivelException e) {
            model.addAttribute("erroNegocio", e.getMessage());
            prepararFormulario(autenticacao, model, equipamento, form);
            return "cliente/orcamento-formulario";
        }
    }

    @GetMapping("/orcamentos/{id}")
    public String detalhes(@PathVariable Long id, Authentication autenticacao, Model model) {
        var orcamento = orcamentos.findByIdAndCliente_Usuario_EmailIgnoreCase(id, autenticacao.getName())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("orcamento", orcamento);
        return "cliente/orcamento-detalhe";
    }

    private void prepararFormulario(Authentication autenticacao, Model model,
                                    com.wattron.model.Equipamento equipamento, SolicitacaoOrcamentoForm form) {
        model.addAttribute("equipamento", equipamento);
        model.addAttribute("enderecos", enderecos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(autenticacao.getName()));
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("form", form);
    }
}
