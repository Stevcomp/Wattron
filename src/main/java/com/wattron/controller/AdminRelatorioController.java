package com.wattron.controller;

import com.wattron.repository.*;
import com.wattron.service.CsvExportService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.*;

@Controller public class AdminRelatorioController {
 private final EquipamentoRepository equipamentos; private final ClienteRepository clientes; private final ContratoRepository contratos; private final PagamentoRepository pagamentos; private final LocacaoRepository locacoes; private final CsvExportService csv;
 public AdminRelatorioController(EquipamentoRepository e,ClienteRepository c,ContratoRepository ct,PagamentoRepository p,LocacaoRepository l,CsvExportService csv){this.equipamentos=e;this.clientes=c;this.contratos=ct;this.pagamentos=p;this.locacoes=l;this.csv=csv;}
 @GetMapping("/admin/exportar/equipamentos") public ResponseEntity<byte[]> equipamentos(){return resposta("equipamentos",List.of("ID","Nome","Marca","Modelo","Diária (R$)","Quantidade","Ativo"),equipamentos.findAll().stream().map(e->(List<?>)List.of(e.getId(),e.getNome(),e.getMarca(),e.getModelo(),e.getValorDiaria(),e.getQuantidadeTotal(),e.isAtivo())).toList());}
 @GetMapping("/admin/exportar/clientes") public ResponseEntity<byte[]> clientes(){return resposta("clientes",List.of("ID","Nome","E-mail","Ativo"),clientes.findAll().stream().map(c->(List<?>)List.of(c.getUsuario().getId(),c.getUsuario().getNome(),c.getUsuario().getEmail(),c.getUsuario().isAtivo())).toList());}
 @GetMapping("/admin/exportar/contratos") public ResponseEntity<byte[]> contratos(){return resposta("contratos",List.of("Contrato","Cliente","Status","Total (R$)"),contratos.findAllByOrderByIdDesc().stream().map(c->(List<?>)List.of(c.getNumero(),c.getOrcamento().getCliente().getUsuario().getNome(),c.getStatus(),c.getOrcamento().getTotal())).toList());}
 @GetMapping("/admin/exportar/pagamentos") public ResponseEntity<byte[]> pagamentos(){return resposta("pagamentos",List.of("Referência","Contrato","Status","Valor (R$)","Confirmado em"),pagamentos.findAll().stream().map(p->(List<?>)List.of(p.getReferencia(),p.getContrato().getNumero(),p.getStatus(),p.getValor(),Objects.toString(p.getConfirmadoEm(),""))).toList());}
 @GetMapping("/admin/exportar/locacoes") public ResponseEntity<byte[]> locacoes(){return resposta("locacoes",List.of("Contrato","Cliente","Equipamento","Início","Fim previsto","Status"),locacoes.findAllByOrderByIdDesc().stream().map(l->(List<?>)List.of(l.getContrato().getNumero(),l.getContrato().getOrcamento().getCliente().getUsuario().getNome(),l.getItemOrcamento().getNomeSnapshot(),l.getDataInicio(),l.getDataFimPrevista(),l.getStatus())).toList());}
 @GetMapping("/admin/exportar/financeiro") public ResponseEntity<byte[]> financeiro(){return resposta("financeiro",List.of("Indicador","Valor (R$)"),List.of(List.of("Receita confirmada",pagamentos.receitaConfirmada()),List.of("Pagamentos pendentes",pagamentos.totalPendente())));}
 private ResponseEntity<byte[]> resposta(String nome,List<String> head,List<? extends List<?>> rows){return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+csv.nome(nome)+"\"").body(csv.gerar(head,rows));}
}
