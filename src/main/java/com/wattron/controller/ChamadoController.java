package com.wattron.controller;

import com.wattron.dto.ChamadoForm;
import com.wattron.dto.RespostaChamadoForm;
import com.wattron.model.StatusChamado;
import com.wattron.repository.ChamadoRepository;
import com.wattron.repository.EquipamentoRepository;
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
public class ChamadoController {
    private final ChamadoRepository chamados;
    private final EquipamentoRepository equipamentos;
    private final ChamadoService service;

    public ChamadoController(ChamadoRepository chamados, EquipamentoRepository equipamentos, ChamadoService service) {
        this.chamados = chamados;
        this.equipamentos = equipamentos;
        this.service = service;
    }

    @GetMapping("/cliente/chamados")
    public String listar(Authentication autenticacao, Model model) {
        model.addAttribute("chamados", chamados.findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc(autenticacao.getName()));
        return "cliente/chamados";
    }

    @GetMapping("/cliente/chamados/novo")
    public String novo(Model model) {
        prepararFormulario(model, new ChamadoForm());
        return "cliente/chamado-formulario";
    }

    @PostMapping("/cliente/chamados")
    public String abrir(@Valid @ModelAttribute("form") ChamadoForm form, BindingResult resultado,
                        Authentication autenticacao, Model model) {
        if (resultado.hasErrors()) {
            prepararFormulario(model, form);
            return "cliente/chamado-formulario";
        }
        service.abrir(autenticacao.getName(), form);
        return "redirect:/cliente/chamados?aberto";
    }

    @GetMapping("/cliente/chamados/{id}")
    public String detalhe(@PathVariable Long id, Authentication autenticacao, Model model) {
        prepararDetalhe(id, autenticacao, model, new RespostaChamadoForm());
        return "cliente/chamado-detalhe";
    }

    @PostMapping("/cliente/chamados/{id}/respostas")
    public String responder(@PathVariable Long id, @Valid @ModelAttribute("form") RespostaChamadoForm form,
                            BindingResult resultado, Authentication autenticacao, Model model) {
        if (resultado.hasErrors()) {
            prepararDetalhe(id, autenticacao, model, form);
            return "cliente/chamado-detalhe";
        }
        service.responderCliente(autenticacao.getName(), id, form.getMensagem());
        return "redirect:/cliente/chamados/" + id + "?resposta";
    }

    private void prepararFormulario(Model model, ChamadoForm form) {
        model.addAttribute("form", form);
        model.addAttribute("equipamentos", equipamentos.findAllByAtivoTrueOrderByNomeAsc());
    }

    private void prepararDetalhe(Long id, Authentication autenticacao, Model model, RespostaChamadoForm form) {
        var chamado = chamados.findByIdAndCliente_Usuario_EmailIgnoreCase(id, autenticacao.getName())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("chamado", chamado);
        model.addAttribute("form", form);
        model.addAttribute("encerrado", chamado.getStatus() == StatusChamado.ENCERRADO);
    }
}
