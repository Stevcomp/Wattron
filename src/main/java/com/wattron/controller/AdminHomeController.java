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
        var receita=pagamentos.receitaConfirmada(); var pendente=pagamentos.totalPendente(); long contratosPagos=pagamentos.contratosPagos();
        model.addAttribute("receitaTotal",receita); model.addAttribute("pagamentosPendentes",pendente);
        model.addAttribute("ticketMedio",contratosPagos==0?java.math.BigDecimal.ZERO:receita.divide(java.math.BigDecimal.valueOf(contratosPagos),2,java.math.RoundingMode.HALF_UP));
        var hoje=java.time.LocalDate.now(); model.addAttribute("receitaMes",pagamentos.receitaEntre(hoje.withDayOfMonth(1).atStartOfDay(),hoje.withDayOfMonth(1).plusMonths(1).atStartOfDay()));
        model.addAttribute("locacoesAtivas",contratos.countByStatusIn(java.util.List.of(com.wattron.model.StatusContrato.EM_ANDAMENTO,com.wattron.model.StatusContrato.ATRASADO)));
        model.addAttribute("manutencoesAtivas",manutencoes.countByStatusIn(java.util.List.of(com.wattron.model.StatusManutencao.AGENDADA,com.wattron.model.StatusManutencao.EM_ANDAMENTO)));
        var inicioSeis=hoje.withDayOfMonth(1).minusMonths(5).atStartOfDay();
        var porMes=pagamentos.receitaMensal(inicioSeis).stream().collect(java.util.stream.Collectors.toMap(row->((Number)row[0]).intValue()+"-"+((Number)row[1]).intValue(),row->(java.math.BigDecimal)row[2]));
        var labels=new java.util.ArrayList<String>(); var valores=new java.util.ArrayList<String>();
        var fmt=new java.text.DecimalFormat("0.00",java.text.DecimalFormatSymbols.getInstance(java.util.Locale.US));
        for(int i=5;i>=0;i--){var mes=hoje.withDayOfMonth(1).minusMonths(i); labels.add(mes.getMonth().getDisplayName(java.time.format.TextStyle.SHORT,java.util.Locale.forLanguageTag("pt-BR"))); valores.add(fmt.format(porMes.getOrDefault(mes.getYear()+"-"+mes.getMonthValue(),java.math.BigDecimal.ZERO)));}
        model.addAttribute("mesesReceita",labels); model.addAttribute("valoresReceita",valores);
        long total= equipamentos.count(); model.addAttribute("estoqueLabels",java.util.List.of("Em operação","Em manutenção","Alugados"));
        model.addAttribute("estoqueValores",java.util.List.of(Math.max(0,total-manutencoes.count()),manutencoes.count(),contratos.countByStatusIn(java.util.List.of(com.wattron.model.StatusContrato.EM_ANDAMENTO,com.wattron.model.StatusContrato.ATRASADO))));
        return "admin/inicio";
    }
}
