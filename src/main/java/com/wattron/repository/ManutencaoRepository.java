package com.wattron.repository;

import com.wattron.model.Manutencao;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {
    long countByStatusIn(java.util.Collection<com.wattron.model.StatusManutencao> status);
    @EntityGraph(attributePaths = {"equipamento", "equipamento.categoria"})
    List<Manutencao> findAllByOrderByInicioDescIdDesc();
    @EntityGraph(attributePaths = {"equipamento", "equipamento.categoria"})
    List<Manutencao> findAllByEquipamento_IdOrderByInicioDescIdDesc(Long equipamentoId);
}
