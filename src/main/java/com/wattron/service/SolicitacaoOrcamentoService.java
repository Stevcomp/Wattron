package com.wattron.service;

import com.wattron.dto.SolicitacaoOrcamentoForm;
import com.wattron.model.ItemOrcamento;
import com.wattron.model.Orcamento;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.EnderecoRepository;
import com.wattron.repository.OrcamentoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitacaoOrcamentoService {
    private static final BigDecimal TARIFA_FRETE_KM = new BigDecimal("6.75");
    private static final BigDecimal DISTANCIA_NAO_CALCULADA = BigDecimal.ZERO.setScale(2);
    private static final BigDecimal FRETE_NAO_CALCULADO = BigDecimal.ZERO.setScale(2);
    private final ClienteRepository clientes;
    private final EnderecoRepository enderecos;
    private final EquipamentoRepository equipamentos;
    private final OrcamentoRepository orcamentos;
    private final CalculadoraOrcamento calculadora;

    public SolicitacaoOrcamentoService(ClienteRepository clientes, EnderecoRepository enderecos,
                                       EquipamentoRepository equipamentos, OrcamentoRepository orcamentos,
                                       CalculadoraOrcamento calculadora) {
        this.clientes = clientes;
        this.enderecos = enderecos;
        this.equipamentos = equipamentos;
        this.orcamentos = orcamentos;
        this.calculadora = calculadora;
    }

    @Transactional
    public Orcamento solicitar(String emailCliente, SolicitacaoOrcamentoForm form) {
        if (form.getDataInicio() == null || form.getDataFim() == null || form.getDataFim().isBefore(form.getDataInicio())) {
            throw new OrcamentoIndisponivelException("Informe um período válido para a locação.");
        }
        var cliente = clientes.findByUsuario_EmailIgnoreCase(emailCliente)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Não encontramos o perfil deste cliente."));
        var endereco = enderecos.findByIdAndCliente_Usuario_EmailIgnoreCase(form.getEnderecoId(), emailCliente)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Selecione um endereço cadastrado na sua conta."));
        var equipamento = equipamentos.findByIdAndAtivoTrueForUpdate(form.getEquipamentoId())
                .orElseThrow(() -> new OrcamentoIndisponivelException("Este equipamento não está disponível no catálogo."));
        int disponiveis = equipamentos.calcularDisponibilidade(equipamento.getId(), form.getDataInicio(), form.getDataFim());
        if (form.getQuantidade() == null || form.getQuantidade() < 1 || form.getQuantidade() > disponiveis) {
            throw new OrcamentoIndisponivelException("Quantidade indisponível no período. Disponíveis: " + disponiveis + ".");
        }

        int dias = calculadora.calcularDiarias(form.getDataInicio(), form.getDataFim());
        BigDecimal subtotal = calculadora.calcularItem(equipamento.getValorDiaria(), form.getQuantidade(), dias);
        String numero = "ORC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(java.util.Locale.ROOT);
        var orcamento = new Orcamento(numero, cliente, endereco, form.getDataInicio(), form.getDataFim(), dias,
                subtotal, FRETE_NAO_CALCULADO, DISTANCIA_NAO_CALCULADA, TARIFA_FRETE_KM, LocalDateTime.now().plusMinutes(30));
        orcamento.adicionarItem(new ItemOrcamento(equipamento, form.getQuantidade(), equipamento.getValorDiaria(), subtotal));
        return orcamentos.save(orcamento);
    }
}
