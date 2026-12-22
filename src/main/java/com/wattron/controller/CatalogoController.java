package com.wattron.controller;

import com.wattron.repository.CategoriaRepository;
import com.wattron.repository.EquipamentoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

@Controller
public class CatalogoController {
    private final EquipamentoRepository equipamentos;
    private final CategoriaRepository categorias;

    public CatalogoController(EquipamentoRepository equipamentos, CategoriaRepository categorias) {
        this.equipamentos = equipamentos;
        this.categorias = categorias;
    }

    @GetMapping("/")
    public String inicio(Model model, Authentication autenticacao) {
        if (autenticacao != null && autenticacao.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"))) {
            return "redirect:/admin";
        }
        model.addAttribute("destaques", equipamentos.findAllByAtivoTrueAndCategoria_AtivaTrueOrderByNomeAsc().stream().limit(3).toList());
        return "public/home";
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) String categoria,
                           @RequestParam(required = false) String busca,
                           @RequestParam(required = false) String ordenar,
                           @RequestParam(required = false) String disponibilidade,
                           @RequestParam(required = false) java.time.LocalDate inicio,
                           @RequestParam(required = false) java.time.LocalDate fim,
                           @RequestParam(defaultValue = "0") int pagina, Model model) {
        var lista = categoria == null || categoria.isBlank()
                ? equipamentos.findAllByAtivoTrueAndCategoria_AtivaTrueOrderByNomeAsc()
                : equipamentos.findAllByAtivoTrueAndCategoria_AtivaTrueAndCategoria_SlugOrderByNomeAsc(categoria);
        if (busca != null && !busca.isBlank()) {
            String termo = busca.trim().toLowerCase(java.util.Locale.ROOT);
            lista = lista.stream().filter(e -> (e.getNome() + " " + e.getMarca() + " " + e.getModelo())
                    .toLowerCase(java.util.Locale.ROOT).contains(termo)).toList();
        }
        if ("nome_desc".equals(ordenar)) lista=lista.stream().sorted(java.util.Comparator.comparing(com.wattron.model.Equipamento::getNome).reversed()).toList();
        else if ("preco_asc".equals(ordenar)) lista=lista.stream().sorted(java.util.Comparator.comparing(com.wattron.model.Equipamento::getValorDiaria)).toList();
        else if ("preco_desc".equals(ordenar)) lista=lista.stream().sorted(java.util.Comparator.comparing(com.wattron.model.Equipamento::getValorDiaria).reversed()).toList();
        if (inicio!=null && fim!=null && !fim.isBefore(inicio)) {
            var comDisponibilidade=lista.stream().filter(e->equipamentos.calcularDisponibilidade(e.getId(),inicio,fim)>0).toList();
            if ("disponivel".equals(disponibilidade)) lista=comDisponibilidade;
            else if ("indisponivel".equals(disponibilidade)) { var disponiveis=comDisponibilidade.stream().map(com.wattron.model.Equipamento::getId).collect(java.util.stream.Collectors.toSet()); lista=lista.stream().filter(e->!disponiveis.contains(e.getId())).toList(); }
        }
        int totalPaginas=Math.max(1,(lista.size()+8)/9); int paginaAtual=Math.max(0,Math.min(pagina,totalPaginas-1));
        model.addAttribute("totalPaginas",totalPaginas); model.addAttribute("pagina",paginaAtual);
        model.addAttribute("equipamentos", lista.stream().skip((long) paginaAtual * 9).limit(9).toList());
        model.addAttribute("totalResultados", lista.size());
        model.addAttribute("categorias", categorias.findAllByAtivaTrueOrderByNomeAsc());
        model.addAttribute("categoriaSelecionada", categoria == null ? "" : categoria);
        model.addAttribute("busca", busca == null ? "" : busca);
        model.addAttribute("ordenacao", ordenar==null?"":ordenar); model.addAttribute("disponibilidade",disponibilidade==null?"":disponibilidade);
        model.addAttribute("inicio",inicio); model.addAttribute("fim",fim);
        return "public/catalogo";
    }

    @GetMapping("/catalogo/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        var equipamento = equipamentos.findByIdAndAtivoTrueAndCategoria_AtivaTrue(id).orElse(null);
        if (equipamento == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND);
        model.addAttribute("equipamento", equipamento);
        return "public/equipamento";
    }

    @GetMapping("/sobre")
    public String sobre() { return "public/sobre"; }

    @GetMapping("/contato")
    public String contato() { return "public/contato"; }
}
