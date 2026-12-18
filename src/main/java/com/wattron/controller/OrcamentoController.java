package com.wattron.controller;

import com.wattron.dto.SolicitacaoOrcamentoForm;
import com.wattron.repository.EnderecoRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.OrcamentoRepository;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.PagamentoRepository;
import com.wattron.model.MetodoPagamento;
import com.wattron.service.PagamentoSimuladoService;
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
    private final ContratoRepository contratos;
    private final PagamentoSimuladoService pagamentoService;
    private final PagamentoRepository pagamentos;
    private final com.wattron.service.ContratoService contratoService;
    public OrcamentoController(EquipamentoRepository equipamentos, EnderecoRepository enderecos,
                               OrcamentoRepository orcamentos, SolicitacaoOrcamentoService solicitacoes,
                               ContratoRepository contratos,
                               PagamentoSimuladoService pagamentoService, PagamentoRepository pagamentos,
                               com.wattron.service.ContratoService contratoService) {
        this.equipamentos = equipamentos;
        this.enderecos = enderecos;
        this.orcamentos = orcamentos;
        this.solicitacoes = solicitacoes;
        this.contratos = contratos;
        this.pagamentoService = pagamentoService;
        this.pagamentos = pagamentos;
        this.contratoService = contratoService;
    }

    @GetMapping("/cliente/contratos")
    public String contratos(Authentication autenticacao, Model model) {
        model.addAttribute("contratos", contratos.findAllByOrcamento_Cliente_Usuario_EmailIgnoreCaseOrderByIdDesc(autenticacao.getName()));
        return "cliente/contratos";
    }

    @GetMapping("/cliente/contratos/{id}")
    public String contrato(@PathVariable Long id, Authentication autenticacao, Model model) {
        var contrato = contratos.findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(id, autenticacao.getName())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("contrato", contrato);
        model.addAttribute("metodosPagamento", MetodoPagamento.values());
        model.addAttribute("pagamento", new PagamentoForm());
        model.addAttribute("pagamentoExistente", pagamentos.findFirstByContrato_IdOrderByIdDesc(id).orElse(null));
        return "cliente/contrato-detalhe";
    }

    @PostMapping("/cliente/contratos/{id}/pagamentos")
    public String pagar(@PathVariable Long id, @ModelAttribute("pagamento") PagamentoForm form,
                        Authentication autenticacao, Model model) {
        try {
            pagamentoService.pagar(autenticacao.getName(), id, form.getMetodo());
            return "redirect:/cliente/contratos/" + id + "?pagamento";
        } catch (com.wattron.service.OrcamentoIndisponivelException e) {
            var contrato = contratos.findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(id, autenticacao.getName())
                    .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
            model.addAttribute("contrato", contrato);
            model.addAttribute("metodosPagamento", MetodoPagamento.values());
            model.addAttribute("pagamento", form);
            model.addAttribute("pagamentoExistente", pagamentos.findFirstByContrato_IdOrderByIdDesc(id).orElse(null));
            model.addAttribute("erroPagamento", e.getMessage());
            return "cliente/contrato-detalhe";
        }
    }

    @PostMapping("/cliente/contratos/{id}/locacoes/{locacaoId}/devolucao")
    public String solicitarDevolucao(@PathVariable Long id, @PathVariable Long locacaoId, Authentication autenticacao) {
        try {
            contratoService.solicitarDevolucao(autenticacao.getName(), id, locacaoId);
            return "redirect:/cliente/contratos/" + id + "?devolucao";
        } catch (OrcamentoIndisponivelException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping("/orcamentos")
    public String listar(Authentication autenticacao, Model model) {
        model.addAttribute("orcamentos", orcamentos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc(autenticacao.getName()));
        return "cliente/orcamentos";
    }

    @PostMapping("/orcamentos/{id}/cancelar")
    public String cancelarOrcamento(@PathVariable Long id, Authentication auth) {
        var orcamento=orcamentos.findByIdAndCliente_Usuario_EmailIgnoreCase(id,auth.getName())
                .orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        if(orcamento.getStatus()!=com.wattron.model.StatusOrcamento.PENDENTE) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"Orçamento não pode mais ser cancelado.");
        try {
            solicitacoes.cancelar(auth.getName(), orcamento.getId());
            return "redirect:/orcamentos/"+id+"?cancelado";
        } catch (OrcamentoIndisponivelException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,e.getMessage());
        }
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

    @GetMapping("/orcamentos/{id}/imprimir")
    public String imprimirOrcamento(@PathVariable Long id,Authentication auth,Model model){
        var o=orcamentos.findByIdAndCliente_Usuario_EmailIgnoreCase(id,auth.getName()).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("orcamento",o); return "documento/orcamento";
    }

    @GetMapping("/cliente/contratos/{id}/imprimir")
    public String imprimirContrato(@PathVariable Long id,Authentication auth,Model model){
        var c=contratos.findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(id,auth.getName()).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("contrato",c); model.addAttribute("pagamento",pagamentos.findFirstByContrato_IdOrderByIdDesc(id).orElse(null)); return "documento/contrato";
    }

    @GetMapping("/cliente/contratos/{id}/comprovante")
    public String imprimirComprovante(@PathVariable Long id,Authentication auth,Model model){
        var c=contratos.findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(id,auth.getName()).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("contrato",c); model.addAttribute("pagamento",pagamentos.findFirstByContrato_IdOrderByIdDesc(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND))); return "documento/comprovante";
    }

    private void prepararFormulario(Authentication autenticacao, Model model,
                                    com.wattron.model.Equipamento equipamento, SolicitacaoOrcamentoForm form) {
        model.addAttribute("equipamento", equipamento);
        model.addAttribute("enderecos", enderecos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(autenticacao.getName()));
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("form", form);
    }
}
