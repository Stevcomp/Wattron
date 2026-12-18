package com.wattron.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wattron.model.ItemOrcamento;
import com.wattron.model.Orcamento;
import com.wattron.model.StatusOrcamento;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.OrcamentoRepository;
import com.wattron.repository.PagamentoRepository;
import com.wattron.model.StatusPagamento;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContratoServiceTest {
    @Mock private OrcamentoRepository orcamentos;
    @Mock private ContratoRepository contratos;
    @Mock private PagamentoRepository pagamentos;
    @Mock private com.wattron.repository.ManutencaoRepository manutencoes;
    @Mock private Orcamento orcamento;
    @Mock private ItemOrcamento item;
    private ContratoService service;

    @BeforeEach
    void preparar() { service = new ContratoService(orcamentos, contratos, pagamentos, manutencoes); }

    @Test
    void aprovaOrcamentoReservadoEGravaLocacao() {
        when(orcamentos.findByIdForUpdate(9L)).thenReturn(Optional.of(orcamento));
        when(orcamento.getStatus()).thenReturn(StatusOrcamento.PENDENTE);
        when(orcamento.getReservaExpiraEm()).thenReturn(LocalDateTime.now().plusMinutes(5));
        when(orcamento.getItens()).thenReturn(List.of(item));
        when(orcamento.getDataInicio()).thenReturn(LocalDate.now());
        when(orcamento.getDataFim()).thenReturn(LocalDate.now().plusDays(1));
        when(contratos.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var contrato = service.aprovarOrcamento(9L);

        assertEquals(1, contrato.getLocacoes().size());
        assertEquals(item, contrato.getLocacoes().getFirst().getItemOrcamento());
        verify(orcamento).aprovar();
        verify(contratos).save(any());
    }

    @Test
    void naoGeraContratoSeReservaExpirou() {
        when(orcamentos.findByIdForUpdate(9L)).thenReturn(Optional.of(orcamento));
        when(orcamento.getStatus()).thenReturn(StatusOrcamento.PENDENTE);
        when(orcamento.getReservaExpiraEm()).thenReturn(LocalDateTime.now().minusSeconds(1));

        assertThrows(OrcamentoIndisponivelException.class, () -> service.aprovarOrcamento(9L));

        verify(contratos, never()).save(any());
        verify(orcamento, never()).aprovar();
    }

    @Test
    void iniciarLocacaoExigePagamentoConfirmado() {
        var contrato = org.mockito.Mockito.mock(com.wattron.model.Contrato.class);
        when(contratos.findByIdForUpdate(12L)).thenReturn(Optional.of(contrato));
        when(pagamentos.existsByContrato_IdAndStatus(12L, StatusPagamento.CONFIRMADO)).thenReturn(false);

        assertThrows(OrcamentoIndisponivelException.class, () -> service.iniciar(12L));
        verify(contrato, never()).iniciar(any());
    }
}
