package com.wattron.controller;

import com.wattron.model.Contrato;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.PagamentoRepository;
import com.wattron.service.ContratoService;
import com.wattron.service.OrcamentoIndisponivelException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminContratoController {
    private final ContratoRepository contratos;
    private final PagamentoRepository pagamentos;
    private final ContratoService service;

    public AdminContratoController(ContratoRepository contratos, PagamentoRepository pagamentos, ContratoService service) {
        this.contratos = contratos;
        this.pagamentos = pagamentos;
        this.service = service;
    }

    @GetMapping("/admin/contratos")
    public String listar(@org.springframework.web.bind.annotation.RequestParam(required = false) String status,
                         @org.springframework.web.bind.annotation.RequestParam(required = false) String statusLocacao,
                         Model model) {
        var lista = contratos.findAllByOrderByIdDesc().stream()
                .filter(c -> status == null || status.isBlank() || c.getStatus().name().equalsIgnoreCase(status))
                .filter(c -> statusLocacao == null || statusLocacao.isBlank() || c.getLocacoes().stream()
                        .anyMatch(l -> l.getStatus().name().equalsIgnoreCase(statusLocacao)))
                .toList();
        model.addAttribute("contratos", lista);
        model.addAttribute("status", status);
        model.addAttribute("statusLocacao", statusLocacao);
        model.addAttribute("statusContratos", com.wattron.model.StatusContrato.values());
        model.addAttribute("statusLocacoes", com.wattron.model.StatusLocacao.values());
        return "admin/contratos";
    }

    @GetMapping("/admin/devolucoes")
    public String devolucoes(Model model) {
        model.addAttribute("contratos", contratos.findAllByOrderByIdDesc().stream()
                .filter(c -> c.getLocacoes().stream().anyMatch(l -> l.getStatus()==com.wattron.model.StatusLocacao.DEVOLUCAO_SOLICITADA)).toList());
        return "admin/devolucoes";
    }

    @GetMapping("/admin/contratos/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        prepararDetalhe(id, model);
        return "admin/contrato-detalhe";
    }

    @PostMapping("/admin/contratos/{id}/iniciar")
    public String iniciar(@PathVariable Long id, RedirectAttributes redirect) {
        return executar(id, redirect, "Locação iniciada.", () -> service.iniciar(id));
    }

    @PostMapping("/admin/contratos/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        return executar(id, redirect, "Contrato cancelado. Pagamentos demonstrativos confirmados foram estornados.", () -> service.cancelar(id));
    }

    @PostMapping("/admin/contratos/{id}/locacoes/{locacaoId}/atraso")
    public String marcarAtrasada(@PathVariable Long id, @PathVariable Long locacaoId, RedirectAttributes redirect) {
        return executar(id, redirect, "Locação marcada como atrasada.", () -> service.marcarAtrasada(id, locacaoId));
    }

    @PostMapping("/admin/contratos/{id}/locacoes/{locacaoId}/devolucao")
    public String devolver(@PathVariable Long id, @PathVariable Long locacaoId, RedirectAttributes redirect) {
        return executar(id, redirect, "Devolução confirmada.", () -> service.devolver(id, locacaoId,
                java.time.LocalDate.now(), "APTA", null, false));
    }

    @PostMapping("/admin/contratos/{id}/locacoes/{locacaoId}/confirmar-devolucao")
    public String confirmarDevolucao(@PathVariable Long id,@PathVariable Long locacaoId,
            @org.springframework.web.bind.annotation.RequestParam String condicao,
            @org.springframework.web.bind.annotation.RequestParam(required=false) String observacoes,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue="false") boolean manutencao,
            @org.springframework.web.bind.annotation.RequestParam(required=false) java.time.LocalDate dataDevolucao,
            RedirectAttributes redirect){
        if (!java.util.Set.of("APTA","DANIFICADA").contains(condicao)) {
            redirect.addFlashAttribute("erro","Selecione uma condição válida para o equipamento.");
            return "redirect:/admin/contratos/"+id;
        }
        return executar(id,redirect,"Devolução confirmada.",()->service.devolver(id,locacaoId,
                dataDevolucao==null?java.time.LocalDate.now():dataDevolucao,condicao,observacoes,manutencao));
    }

    private String executar(Long id, RedirectAttributes redirect, String sucesso, AcaoContrato acao) {
        try {
            acao.executar();
            redirect.addFlashAttribute("sucesso", sucesso);
        } catch (OrcamentoIndisponivelException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/contratos/" + id;
    }

    private void prepararDetalhe(Long id, Model model) {
        Contrato contrato = contratos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("contrato", contrato);
        model.addAttribute("locacoesPendentes", contrato.getLocacoes().stream()
                .filter(l -> l.getStatus() == com.wattron.model.StatusLocacao.DEVOLUCAO_SOLICITADA).toList());
        model.addAttribute("pagamento", pagamentos.findFirstByContrato_IdOrderByIdDesc(id).orElse(null));
    }

    @FunctionalInterface
    private interface AcaoContrato {
        Contrato executar();
    }
}
