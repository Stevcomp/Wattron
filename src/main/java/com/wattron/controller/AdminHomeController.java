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
    private final com.wattron.repository.LocacaoRepository locacoes;
    private final com.wattron.repository.ChamadoRepository chamados;

    public AdminHomeController(EquipamentoRepository equipamentos, ClienteRepository clientes,
                               OrcamentoRepository orcamentos, ContratoRepository contratos,
                               ManutencaoRepository manutencoes, PagamentoRepository pagamentos, com.wattron.repository.LocacaoRepository locacoes, com.wattron.repository.ChamadoRepository chamados) {
        this.equipamentos = equipamentos; this.clientes = clientes; this.orcamentos = orcamentos;
        this.contratos = contratos; this.manutencoes = manutencoes; this.pagamentos = pagamentos; this.locacoes=locacoes; this.chamados=chamados;
    }

    @GetMapping("/admin")
    public String inicio(Model model) {
        model.addAttribute("totalEquipamentos", equipamentos.count());
        var hoje=java.time.LocalDate.now();
        int disponiveis=0;
        int estoqueAtivo=0;
        for(var equipamento:equipamentos.findAllByAtivoTrueOrderByNomeAsc()) {
            estoqueAtivo+=equipamento.getQuantidadeTotal();
            disponiveis+=Math.max(0,equipamentos.calcularDisponibilidade(equipamento.getId(),hoje,hoje));
        }
        model.addAttribute("equipamentosDisponiveis", disponiveis);
        var statusLocacaoAtiva=java.util.List.of(com.wattron.model.StatusLocacao.EM_ANDAMENTO,com.wattron.model.StatusLocacao.ATRASADA,com.wattron.model.StatusLocacao.DEVOLUCAO_SOLICITADA);
        model.addAttribute("equipamentosAlugados", locacoes.sumQuantidadeByStatusIn(statusLocacaoAtiva));
        model.addAttribute("totalClientes", clientes.count());
        model.addAttribute("totalOrcamentos", orcamentos.count());
        model.addAttribute("orcamentosPendentes", orcamentos.countByStatus(com.wattron.model.StatusOrcamento.PENDENTE));
        model.addAttribute("totalContratos", contratos.count());
        model.addAttribute("operacoesRecentes", contratos.findAllByOrderByIdDesc().stream().limit(6).toList());
        model.addAttribute("devolucoesPendentes", locacoes.countByStatusIn(java.util.List.of(com.wattron.model.StatusLocacao.DEVOLUCAO_SOLICITADA)));
        model.addAttribute("totalManutencoes", manutencoes.count());
        model.addAttribute("totalPagamentos", pagamentos.count());
        var receita=pagamentos.receitaConfirmada(); var pendente=pagamentos.totalPendente(); long contratosPagos=pagamentos.contratosPagos();
        model.addAttribute("receitaTotal",receita); model.addAttribute("pagamentosPendentes",pendente);
        model.addAttribute("ticketMedio",contratosPagos==0?java.math.BigDecimal.ZERO:receita.divide(java.math.BigDecimal.valueOf(contratosPagos),2,java.math.RoundingMode.HALF_UP));
        model.addAttribute("receitaMes",pagamentos.receitaEntre(hoje.withDayOfMonth(1).atStartOfDay(),hoje.withDayOfMonth(1).plusMonths(1).atStartOfDay()));
        model.addAttribute("locacoesAtivas",locacoes.countByStatusIn(statusLocacaoAtiva));
        model.addAttribute("locacoesAtrasadas",locacoes.countByStatusIn(java.util.List.of(com.wattron.model.StatusLocacao.ATRASADA)));
        model.addAttribute("chamadosAbertos",chamados.findAllByOrderByIdDesc().stream().filter(c -> c.getStatus()==com.wattron.model.StatusChamado.ABERTO || c.getStatus()==com.wattron.model.StatusChamado.EM_ATENDIMENTO).count());

        model.addAttribute("manutencoesAtivas",manutencoes.countByStatusIn(java.util.List.of(com.wattron.model.StatusManutencao.AGENDADA,com.wattron.model.StatusManutencao.EM_ANDAMENTO)));
        var inicioSeis=hoje.withDayOfMonth(1).minusMonths(5).atStartOfDay();
        var porMes=pagamentos.receitaMensal(inicioSeis).stream().collect(java.util.stream.Collectors.toMap(row->((Number)row[0]).intValue()+"-"+((Number)row[1]).intValue(),row->(java.math.BigDecimal)row[2]));
        var labels=new java.util.ArrayList<String>(); var valores=new java.util.ArrayList<String>();
        var fmt=new java.text.DecimalFormat("0.00",java.text.DecimalFormatSymbols.getInstance(java.util.Locale.US));
        for(int i=5;i>=0;i--){var mes=hoje.withDayOfMonth(1).minusMonths(i); labels.add(mes.getMonth().getDisplayName(java.time.format.TextStyle.SHORT,java.util.Locale.forLanguageTag("pt-BR"))); valores.add(fmt.format(porMes.getOrDefault(mes.getYear()+"-"+mes.getMonthValue(),java.math.BigDecimal.ZERO)));}
        model.addAttribute("mesesReceita",labels); model.addAttribute("valoresReceita",valores);
        long alugados=locacoes.sumQuantidadeByStatusIn(statusLocacaoAtiva);
        int emManutencao=manutencoes.findAll().stream()
                .filter(m -> m.getStatus()==com.wattron.model.StatusManutencao.EM_ANDAMENTO
                        || (m.getStatus()==com.wattron.model.StatusManutencao.AGENDADA
                            && !m.getInicio().isAfter(hoje) && !m.getPrevisaoFim().isBefore(hoje)))
                .mapToInt(com.wattron.model.Manutencao::getQuantidade).sum();
        model.addAttribute("equipamentosEmManutencao",emManutencao);
        int reservados=Math.max(0,estoqueAtivo-disponiveis-(int)alugados-emManutencao);
        model.addAttribute("estoqueLabels",java.util.List.of("Dispon\u00EDveis","Alugados","Reservados","Em manuten\u00E7\u00E3o"));
        model.addAttribute("estoqueValores",java.util.List.of(disponiveis,alugados,reservados,emManutencao));
        return "admin/inicio";
    }
}
