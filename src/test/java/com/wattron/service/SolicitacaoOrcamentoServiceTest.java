package com.wattron.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wattron.dto.SolicitacaoOrcamentoForm;
import com.wattron.model.Cliente;
import com.wattron.model.Endereco;
import com.wattron.model.Equipamento;
import com.wattron.model.Orcamento;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EnderecoRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.OrcamentoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitacaoOrcamentoServiceTest {
    @Mock private ClienteRepository clientes;
    @Mock private EnderecoRepository enderecos;
    @Mock private EquipamentoRepository equipamentos;
    @Mock private OrcamentoRepository orcamentos;
    @Mock private Cliente cliente;
    @Mock private Endereco endereco;
    @Mock private Equipamento equipamento;
    private SolicitacaoOrcamentoService service;

    @BeforeEach
    void preparar() {
        service = new SolicitacaoOrcamentoService(clientes, enderecos, equipamentos, orcamentos,
                new CalculadoraOrcamento(new FreteProperties("6.75")));
    }

    @Test
    void criaOrcamentoComPrecoCongeladoEReservaTemporaria() {
        var form = formulario(LocalDate.now(), LocalDate.now().plusDays(2), 2);
        when(clientes.findByUsuario_EmailIgnoreCase("cliente@example.com")).thenReturn(Optional.of(cliente));
        when(enderecos.findByIdAndCliente_Usuario_EmailIgnoreCase(4L, "cliente@example.com")).thenReturn(Optional.of(endereco));
        when(equipamentos.findByIdAndAtivoTrueForUpdate(7L)).thenReturn(Optional.of(equipamento));
        when(equipamentos.calcularDisponibilidade(7L, form.getDataInicio(), form.getDataFim())).thenReturn(3);
        when(equipamento.getId()).thenReturn(7L);
        when(equipamento.getNome()).thenReturn("Escavadeira");
        when(equipamento.getMarca()).thenReturn("Wattron");
        when(equipamento.getModelo()).thenReturn("EX-200");
        when(equipamento.getValorDiaria()).thenReturn(new BigDecimal("10.00"));
        when(orcamentos.save(any(Orcamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var salvo = service.solicitar("cliente@example.com", form);

        assertEquals(3, salvo.getDiasCobrados());
        assertEquals(new BigDecimal("60.00"), salvo.getTotal());
        assertEquals(new BigDecimal("0.00"), salvo.getValorFrete());
        assertEquals(new BigDecimal("6.75"), salvo.getTarifaFreteKm());
        assertEquals(1, salvo.getItens().size());
        assertEquals("Escavadeira", salvo.getItens().getFirst().getNomeSnapshot());
        assertEquals(new BigDecimal("10.00"), salvo.getItens().getFirst().getValorDiariaSnapshot());
        assertEquals(2, salvo.getItens().getFirst().getQuantidade());
        org.junit.jupiter.api.Assertions.assertNotNull(salvo.getReservaExpiraEm());
        verify(equipamentos).findByIdAndAtivoTrueForUpdate(7L);
    }

    @Test
    void naoCriaOrcamentoQuandoEstoqueNoPeriodoNaoESuficiente() {
        var form = formulario(LocalDate.now(), LocalDate.now(), 2);
        when(clientes.findByUsuario_EmailIgnoreCase("cliente@example.com")).thenReturn(Optional.of(cliente));
        when(enderecos.findByIdAndCliente_Usuario_EmailIgnoreCase(4L, "cliente@example.com")).thenReturn(Optional.of(endereco));
        when(equipamentos.findByIdAndAtivoTrueForUpdate(7L)).thenReturn(Optional.of(equipamento));
        when(equipamentos.calcularDisponibilidade(7L, form.getDataInicio(), form.getDataFim())).thenReturn(1);
        when(equipamento.getId()).thenReturn(7L);

        assertThrows(OrcamentoIndisponivelException.class, () -> service.solicitar("cliente@example.com", form));

        verify(orcamentos, never()).save(any());
    }

    @Test
    void exigeDistanciaInformadaQuandoClienteEscolheEntrega() {
        var form = formulario(LocalDate.now(), LocalDate.now(), 1);
        form.setEntrega(true);

        assertThrows(OrcamentoIndisponivelException.class,
                () -> service.solicitar("cliente@example.com", form));

        verify(orcamentos, never()).save(any());
    }

    @Test
    void entregaUsaDistanciaInformadaECalculaTarifaEstimativa() {
        var form = formulario(LocalDate.now(), LocalDate.now(), 1);
        form.setEntrega(true);
        form.setDistanciaKm(new BigDecimal("12.50"));
        when(clientes.findByUsuario_EmailIgnoreCase("cliente@example.com")).thenReturn(Optional.of(cliente));
        when(enderecos.findByIdAndCliente_Usuario_EmailIgnoreCase(4L, "cliente@example.com")).thenReturn(Optional.of(endereco));
        when(equipamentos.findByIdAndAtivoTrueForUpdate(7L)).thenReturn(Optional.of(equipamento));
        when(equipamentos.calcularDisponibilidade(7L, form.getDataInicio(), form.getDataFim())).thenReturn(1);
        when(equipamento.getId()).thenReturn(7L);
        when(equipamento.getValorDiaria()).thenReturn(new BigDecimal("10.00"));
        when(equipamento.getNome()).thenReturn("Demo"); when(equipamento.getMarca()).thenReturn("M"); when(equipamento.getModelo()).thenReturn("X");
        when(orcamentos.save(any(Orcamento.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var saved = service.solicitar("cliente@example.com", form);
        assertEquals(new BigDecimal("94.38"), saved.getTotal());
    }

    @Test
    void registraNoHistoricoAmesmaTarifaUsadaNoCalculo() {
        service = new SolicitacaoOrcamentoService(clientes, enderecos, equipamentos, orcamentos,
                new CalculadoraOrcamento(new FreteProperties("9.20")));
        var form = formulario(LocalDate.now(), LocalDate.now(), 1);
        form.setEntrega(true);
        form.setDistanciaKm(new BigDecimal("5"));
        when(clientes.findByUsuario_EmailIgnoreCase("cliente@example.com")).thenReturn(Optional.of(cliente));
        when(enderecos.findByIdAndCliente_Usuario_EmailIgnoreCase(4L, "cliente@example.com")).thenReturn(Optional.of(endereco));
        when(equipamentos.findByIdAndAtivoTrueForUpdate(7L)).thenReturn(Optional.of(equipamento));
        when(equipamentos.calcularDisponibilidade(7L, form.getDataInicio(), form.getDataFim())).thenReturn(1);
        when(equipamento.getId()).thenReturn(7L);
        when(equipamento.getValorDiaria()).thenReturn(new BigDecimal("10.00"));
        when(equipamento.getNome()).thenReturn("Demo"); when(equipamento.getMarca()).thenReturn("M"); when(equipamento.getModelo()).thenReturn("X");
        when(orcamentos.save(any(Orcamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var saved = service.solicitar("cliente@example.com", form);

        assertEquals(new BigDecimal("9.20"), saved.getTarifaFreteKm());
        assertEquals(new BigDecimal("46.00"), saved.getTotal().subtract(saved.getSubtotal()));
    }

    private SolicitacaoOrcamentoForm formulario(LocalDate inicio, LocalDate fim, int quantidade) {
        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(7L);
        form.setEnderecoId(4L);
        form.setDataInicio(inicio);
        form.setDataFim(fim);
        form.setQuantidade(quantidade);
        return form;
    }
}
