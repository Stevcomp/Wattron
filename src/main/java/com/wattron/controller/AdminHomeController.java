package com.wattron.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.OrcamentoRepository;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.ManutencaoRepository;
import com.wattron.repository.PagamentoRepository;

@Controller
public class AdminHomeController {
    private final EquipamentoRepository equipamentos;
    private final ClienteRepository clientes;
    private final OrcamentoRepository orcamentos;
    private final ContratoRepository contratos;
    private final ManutencaoRepository manutencoes;
    private final PagamentoRepository pagamentos;

    public AdminHomeController(EquipamentoRepository equipamentos, ClienteRepository clientes,
                               OrcamentoRepository orcamentos, ContratoRepository contratos,
                               ManutencaoRepository manutencoes, PagamentoRepository pagamentos) {
        this.equipamentos = equipamentos; this.clientes = clientes; this.orcamentos = orcamentos;
        this.contratos = contratos; this.manutencoes = manutencoes; this.pagamentos = pagamentos;
    }

    @GetMapping("/admin")
    public String inicio(Model model) {
        model.addAttribute("totalEquipamentos", equipamentos.count());
        model.addAttribute("totalClientes", clientes.count());
        model.addAttribute("totalOrcamentos", orcamentos.count());
        model.addAttribute("totalContratos", contratos.count());
        model.addAttribute("totalManutencoes", manutencoes.count());
        model.addAttribute("totalPagamentos", pagamentos.count());
        return "admin/inicio";
    }
}
