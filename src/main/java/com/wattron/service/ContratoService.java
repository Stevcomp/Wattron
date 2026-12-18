package com.wattron.service;

import com.wattron.model.Contrato;
import com.wattron.model.Locacao;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.OrcamentoRepository;
import com.wattron.repository.PagamentoRepository;
import com.wattron.repository.ManutencaoRepository;
import com.wattron.model.Manutencao;
import com.wattron.model.StatusPagamento;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContratoService {
    private final OrcamentoRepository orcamentos;
    private final ContratoRepository contratos;
    private final PagamentoRepository pagamentos;
    private final ManutencaoRepository manutencoes;

    public ContratoService(OrcamentoRepository orcamentos, ContratoRepository contratos, PagamentoRepository pagamentos, ManutencaoRepository manutencoes) {
        this.orcamentos = orcamentos;
        this.contratos = contratos;
        this.pagamentos = pagamentos;
        this.manutencoes = manutencoes;
    }

    @Transactional
    public Contrato aprovarOrcamento(Long orcamentoId) {
        var orcamento = orcamentos.findByIdForUpdate(orcamentoId)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Orçamento não encontrado."));
        if (orcamento.getStatus() != com.wattron.model.StatusOrcamento.PENDENTE) {
            throw new OrcamentoIndisponivelException("Este orçamento já foi processado.");
        }
        if (orcamento.getReservaExpiraEm() == null || orcamento.getReservaExpiraEm().isBefore(java.time.LocalDateTime.now())) {
            throw new OrcamentoIndisponivelException("A reserva do orçamento expirou. Solicite uma nova proposta.");
        }
        orcamento.aprovar();
        String numero = "CTR-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(java.util.Locale.ROOT);
        var contrato = new Contrato(numero, orcamento);
        for (var item : orcamento.getItens()) {
            contrato.adicionarLocacao(new Locacao(item, orcamento.getDataInicio(), orcamento.getDataFim()));
        }
        return contratos.save(contrato);
    }

    @Transactional
    public Contrato iniciar(Long contratoId) {
        var contrato = carregarParaAtualizar(contratoId);
        if (!pagamentos.existsByContrato_IdAndStatus(contratoId, StatusPagamento.CONFIRMADO)) {
            throw new OrcamentoIndisponivelException("Confirme o pagamento demonstrativo antes de iniciar a locação.");
        }
        try {
            contrato.iniciar(LocalDate.now());
            return contrato;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new OrcamentoIndisponivelException(e.getMessage());
        }
    }

    @Transactional
    public Contrato marcarAtrasada(Long contratoId, Long locacaoId) {
        var contrato = carregarParaAtualizar(contratoId);
        try {
            contrato.marcarAtrasada(locacaoId, LocalDate.now());
            return contrato;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new OrcamentoIndisponivelException(e.getMessage());
        }
    }

    @Transactional
    public Contrato devolver(Long contratoId, Long locacaoId) {
        return devolver(contratoId,locacaoId,LocalDate.now(),"APTA",null,false);
    }

    @Transactional
    public Contrato devolver(Long contratoId, Long locacaoId, LocalDate data, String condicao, String observacoes, boolean encaminharManutencao) {
        if (data == null || data.isAfter(LocalDate.now())) throw new OrcamentoIndisponivelException("A data efetiva não pode estar no futuro.");
        if (condicao == null || !java.util.Set.of("APTA", "DANIFICADA").contains(condicao)) throw new OrcamentoIndisponivelException("Condição inválida.");
        if (observacoes != null && observacoes.length() > 2000) throw new OrcamentoIndisponivelException("As observações excedem 2.000 caracteres.");
        encaminharManutencao = encaminharManutencao || "DANIFICADA".equals(condicao);
        var contrato = carregarParaAtualizar(contratoId);
        try {
            var locacao=contrato.getLocacoes().stream().filter(l->l.getId().equals(locacaoId)).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("Locação não encontrada neste contrato."));
            contrato.devolver(locacaoId, data, LocalDateTime.now(), condicao, observacoes);
            if(encaminharManutencao){
                var manutencao=new Manutencao(locacao.getItemOrcamento().getEquipamento(),locacao.getItemOrcamento().getQuantidade(),
                        "Inspeção após devolução",observacoes,data,data.plusDays(30));
                manutencao.iniciar(data); manutencoes.save(manutencao);
            }
            return contrato;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new OrcamentoIndisponivelException(e.getMessage());
        }
    }

    @Transactional
    public Contrato solicitarDevolucao(String email, Long contratoId, Long locacaoId) {
        var contrato = contratos.findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(contratoId, email)
                .flatMap(c -> contratos.findByIdForUpdate(contratoId))
                .orElseThrow(() -> new OrcamentoIndisponivelException("Contrato não encontrado."));
        try {
            contrato.solicitarDevolucao(locacaoId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new OrcamentoIndisponivelException(e.getMessage());
        }
        return contrato;
    }

    @Transactional
    public Contrato cancelar(Long contratoId) {
        var contrato = carregarParaAtualizar(contratoId);
        if (contrato.getStatus() != com.wattron.model.StatusContrato.AGENDADO) {
            throw new OrcamentoIndisponivelException("Somente contratos agendados podem ser cancelados.");
        }
        var pagamento = pagamentos.findFirstByContrato_IdOrderByIdDesc(contratoId).orElse(null);
        if (pagamento != null && pagamento.getStatus() == StatusPagamento.CONFIRMADO) pagamento.estornar();
        try {
            contrato.cancelar(LocalDateTime.now());
            return contrato;
        } catch (IllegalStateException e) {
            throw new OrcamentoIndisponivelException(e.getMessage());
        }
    }

    private Contrato carregarParaAtualizar(Long contratoId) {
        return contratos.findByIdForUpdate(contratoId)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Contrato não encontrado."));
    }
}
