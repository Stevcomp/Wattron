package com.wattron.service;

import com.wattron.dto.SolicitacaoOrcamentoForm;
import com.wattron.model.ItemOrcamento;
import com.wattron.model.Orcamento;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.EnderecoRepository;
import com.wattron.repository.OrcamentoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitacaoOrcamentoService {
    private static final BigDecimal DISTANCIA_PADRAO_KM = BigDecimal.ZERO.setScale(2);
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
        if (form.isEntrega() && form.getDistanciaKm() == null) {
            throw new OrcamentoIndisponivelException("Informe a distância estimada para calcular a entrega.");
        }
        if (form.getDistanciaKm() != null && form.getDistanciaKm().signum() < 0) {
            throw new OrcamentoIndisponivelException("A distância estimada não pode ser negativa.");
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
        BigDecimal distancia = form.isEntrega()
                ? (form.getDistanciaKm() == null ? DISTANCIA_PADRAO_KM : form.getDistanciaKm())
                : DISTANCIA_PADRAO_KM;
        distancia = distancia.setScale(2, RoundingMode.HALF_UP);
        BigDecimal tarifaFrete = calculadora.getTarifaFretePorKm();
        BigDecimal frete = calculadora.calcularFrete(distancia, tarifaFrete);
        var orcamento = new Orcamento(numero, cliente, endereco, form.getDataInicio(), form.getDataFim(), dias,
                subtotal, frete, distancia,
                tarifaFrete, LocalDateTime.now().plusMinutes(30));
        orcamento.adicionarItem(new ItemOrcamento(equipamento, form.getQuantidade(), equipamento.getValorDiaria(), subtotal));
        return orcamentos.save(orcamento);
    }

    @Transactional
    public Orcamento cancelar(String emailCliente, Long orcamentoId) {
        var orcamento = orcamentos.findByIdForUpdate(orcamentoId)
                .filter(o -> o.getCliente().getUsuario().getEmail().equalsIgnoreCase(emailCliente))
                .orElseThrow(() -> new OrcamentoIndisponivelException("Orcamento nao encontrado."));
        try {
            orcamento.cancelar();
            return orcamento;
        } catch (IllegalStateException e) {
            throw new OrcamentoIndisponivelException(e.getMessage());
        }
    }
}
