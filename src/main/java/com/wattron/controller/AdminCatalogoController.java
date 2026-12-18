package com.wattron.controller;

import com.wattron.dto.CategoriaForm;
import com.wattron.dto.EquipamentoForm;
import com.wattron.service.AdminCatalogoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminCatalogoController {
    private final AdminCatalogoService catalogo;

    public AdminCatalogoController(AdminCatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/admin/catalogo")
    public String listar(@RequestParam(required = false) String busca,
                         @RequestParam(required = false) Long categoriaId,
                         @RequestParam(required = false) Boolean ativo,
                         Model model) {
        var termo = busca == null ? "" : busca.trim().toLowerCase(java.util.Locale.ROOT);
        model.addAttribute("categorias", catalogo.listarCategorias());
        model.addAttribute("equipamentos", catalogo.listarEquipamentos().stream()
                .filter(e -> termo.isEmpty() || (e.getNome() + " " + e.getMarca() + " " + e.getModelo()).toLowerCase(java.util.Locale.ROOT).contains(termo))
                .filter(e -> categoriaId == null || e.getCategoria().getId().equals(categoriaId))
                .filter(e -> ativo == null || e.isAtivo() == ativo)
                .toList());
        model.addAttribute("busca", busca);
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("ativo", ativo);
        return "admin/catalogo";
    }

    @GetMapping("/admin/categorias/nova")
    public String novaCategoria(Model model) {
        model.addAttribute("form", new CategoriaForm());
        model.addAttribute("categoriaId", null);
        return "admin/categoria-formulario";
    }

    @GetMapping("/admin/categorias/{id}/editar")
    public String editarCategoria(@PathVariable Long id, Model model) {
        var categoria = catalogo.obterCategoria(id);
        var form = new CategoriaForm();
        form.setNome(categoria.getNome());
        form.setDescricao(categoria.getDescricao());
        model.addAttribute("form", form);
        model.addAttribute("categoriaId", id);
        return "admin/categoria-formulario";
    }

    @PostMapping("/admin/categorias")
    public String criarCategoria(@Valid @ModelAttribute("form") CategoriaForm form, BindingResult resultado, Model model) {
        return salvarCategoria(null, form, resultado, model);
    }

    @PostMapping("/admin/categorias/{id}")
    public String atualizarCategoria(@PathVariable Long id, @Valid @ModelAttribute("form") CategoriaForm form,
                                     BindingResult resultado, Model model) {
        return salvarCategoria(id, form, resultado, model);
    }

    private String salvarCategoria(Long id, CategoriaForm form, BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("categoriaId", id);
            return "admin/categoria-formulario";
        }
        try {
            catalogo.salvarCategoria(id, form);
            return "redirect:/admin/catalogo?categoriaSalva";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("categoriaId", id);
            return "admin/categoria-formulario";
        }
    }

    @PostMapping("/admin/categorias/{id}/status")
    public String alterarStatusCategoria(@PathVariable Long id) {
        catalogo.alterarStatusCategoria(id);
        return "redirect:/admin/catalogo?statusAlterado";
    }

    @GetMapping("/admin/equipamentos/novo")
    public String novoEquipamento(Model model) {
        model.addAttribute("form", new EquipamentoForm());
        model.addAttribute("equipamentoId", null);
        model.addAttribute("categorias", catalogo.listarCategorias().stream().filter(c -> c.isAtiva()).toList());
        return "admin/equipamento-formulario";
    }

    @GetMapping("/admin/equipamentos/{id}/editar")
    public String editarEquipamento(@PathVariable Long id, Model model) {
        var equipamento = catalogo.obterEquipamento(id);
        var form = new EquipamentoForm();
        form.setCategoriaId(equipamento.getCategoria().getId());
        form.setNome(equipamento.getNome());
        form.setMarca(equipamento.getMarca());
        form.setModelo(equipamento.getModelo());
        form.setDescricao(equipamento.getDescricao());
        form.setImagemUrl(equipamento.getImagemUrl());
        form.setValorDiaria(equipamento.getValorDiaria());
        form.setQuantidadeTotal(equipamento.getQuantidadeTotal());
        model.addAttribute("form", form);
        model.addAttribute("equipamentoId", id);
        model.addAttribute("categorias", catalogo.listarCategorias().stream().filter(c -> c.isAtiva()).toList());
        return "admin/equipamento-formulario";
    }

    @PostMapping("/admin/equipamentos")
    public String criarEquipamento(@Valid @ModelAttribute("form") EquipamentoForm form, BindingResult resultado, Model model) {
        return salvarEquipamento(null, form, resultado, model);
    }

    @PostMapping("/admin/equipamentos/{id}")
    public String atualizarEquipamento(@PathVariable Long id, @Valid @ModelAttribute("form") EquipamentoForm form,
                                       BindingResult resultado, Model model) {
        return salvarEquipamento(id, form, resultado, model);
    }

    private String salvarEquipamento(Long id, EquipamentoForm form, BindingResult resultado, Model model) {
        if (resultado.hasErrors()) return prepararErroEquipamento(id, form, model);
        try {
            catalogo.salvarEquipamento(id, form);
            return "redirect:/admin/catalogo?equipamentoSalvo";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return prepararErroEquipamento(id, form, model);
        }
    }

    private String prepararErroEquipamento(Long id, EquipamentoForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("equipamentoId", id);
        model.addAttribute("categorias", catalogo.listarCategorias().stream().filter(c -> c.isAtiva()).toList());
        return "admin/equipamento-formulario";
    }

    @PostMapping("/admin/equipamentos/{id}/status")
    public String alterarStatusEquipamento(@PathVariable Long id) {
        catalogo.alterarStatusEquipamento(id);
        return "redirect:/admin/catalogo?statusAlterado";
    }

}
