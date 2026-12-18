package com.wattron.service;

import com.wattron.model.Contrato;
import com.wattron.model.Locacao;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.OrcamentoRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContratoService {
    private final OrcamentoRepository orcamentos;
    private final ContratoRepository contratos;

    public ContratoService(OrcamentoRepository orcamentos, ContratoRepository contratos) {
        this.orcamentos = orcamentos;
        this.contratos = contratos;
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
}
