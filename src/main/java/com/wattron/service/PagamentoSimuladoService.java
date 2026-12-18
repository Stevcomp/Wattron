package com.wattron.service;

import com.wattron.model.MetodoPagamento;
import com.wattron.model.Pagamento;
import com.wattron.model.StatusPagamento;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.PagamentoRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoSimuladoService {
    private final ContratoRepository contratos;
    private final PagamentoRepository pagamentos;

    public PagamentoSimuladoService(ContratoRepository contratos, PagamentoRepository pagamentos) {
        this.contratos = contratos;
        this.pagamentos = pagamentos;
    }

    @Transactional
    public Pagamento pagar(String emailCliente, Long contratoId, MetodoPagamento metodo) {
        if (metodo == null) throw new OrcamentoIndisponivelException("Selecione uma forma de pagamento demonstrativa.");
        contratos.findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(contratoId, emailCliente)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Contrato não encontrado."));
        var contrato = contratos.findByIdForUpdate(contratoId)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Contrato não encontrado."));
        if (contrato.getStatus() == com.wattron.model.StatusContrato.CANCELADO) {
            throw new OrcamentoIndisponivelException("Não é possível pagar um contrato cancelado.");
        }
        if (pagamentos.existsByContrato_IdAndStatus(contratoId, StatusPagamento.CONFIRMADO)) {
            throw new OrcamentoIndisponivelException("Este contrato já possui um pagamento demonstrativo.");
        }
        String referencia = "SIM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(java.util.Locale.ROOT);
        var pagamento = new Pagamento(contrato, metodo, contrato.getOrcamento().getTotal(), referencia, LocalDateTime.now());
        return pagamentos.save(pagamento);
    }
}
