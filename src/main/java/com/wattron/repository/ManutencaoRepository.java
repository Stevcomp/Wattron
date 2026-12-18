package com.wattron.repository;

import com.wattron.model.Manutencao;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {
    @EntityGraph(attributePaths = {"equipamento", "equipamento.categoria"})
    List<Manutencao> findAllByOrderByInicioDescIdDesc();
}
