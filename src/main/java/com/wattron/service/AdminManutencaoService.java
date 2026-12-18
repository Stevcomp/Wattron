package com.wattron.service;

import com.wattron.dto.ManutencaoForm;
import com.wattron.model.Manutencao;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.ManutencaoRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminManutencaoService {
    private final ManutencaoRepository manutencoes;
    private final EquipamentoRepository equipamentos;

    public AdminManutencaoService(ManutencaoRepository manutencoes, EquipamentoRepository equipamentos) {
        this.manutencoes = manutencoes;
        this.equipamentos = equipamentos;
    }

    @Transactional(readOnly = true)
    public java.util.List<Manutencao> listar() {
        return manutencoes.findAllByOrderByInicioDescIdDesc();
    }

    @Transactional(readOnly=true)
    public java.util.List<Manutencao> listarPorEquipamento(Long equipamentoId){
        if(!equipamentos.existsById(equipamentoId)) throw new IllegalArgumentException("Equipamento não encontrado.");
        return manutencoes.findAllByEquipamento_IdOrderByInicioDescIdDesc(equipamentoId);
    }

    @Transactional
    public Manutencao agendar(ManutencaoForm form) {
        if (form.getEquipamentoId() == null || form.getQuantidade() == null || form.getQuantidade() < 1
                || form.getInicio() == null || form.getPrevisaoFim() == null || form.getMotivo() == null || form.getMotivo().isBlank()) {
            throw new IllegalArgumentException("Preencha o equipamento, a quantidade, o motivo e o período.");
        }
        if (form.getInicio().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A data de início não pode estar no passado.");
        }
        if (form.getPrevisaoFim().isBefore(form.getInicio())) {
            throw new IllegalArgumentException("A previsão de término precisa ser igual ou posterior ao início.");
        }
        var equipamento = equipamentos.findByIdForUpdate(form.getEquipamentoId())
                .orElseThrow(() -> new IllegalArgumentException("Equipamento não encontrado."));
        int disponivel = equipamentos.calcularDisponibilidade(equipamento.getId(), form.getInicio(), form.getPrevisaoFim());
        if (form.getQuantidade() > disponivel) {
            throw new IllegalArgumentException("Estoque insuficiente nesse período. Disponível para manutenção: " + disponivel + ".");
        }
        String observacoes = form.getObservacoes() == null || form.getObservacoes().isBlank() ? null : form.getObservacoes().trim();
        return manutencoes.save(new Manutencao(equipamento, form.getQuantidade(), form.getMotivo().trim(),
                observacoes, form.getInicio(), form.getPrevisaoFim()));
    }

    @Transactional
    public Manutencao iniciar(Long id) {
        var manutencao = carregar(id);
        manutencao.iniciar(LocalDate.now());
        return manutencao;
    }

    @Transactional
    public Manutencao concluir(Long id) {
        var manutencao = carregar(id);
        manutencao.concluir(LocalDate.now());
        return manutencao;
    }

    @Transactional
    public Manutencao cancelar(Long id) {
        var manutencao = carregar(id);
        manutencao.cancelar();
        return manutencao;
    }

    private Manutencao carregar(Long id) {
        return manutencoes.findById(id).orElseThrow(() -> new IllegalArgumentException("Manutenção não encontrada."));
    }
}
