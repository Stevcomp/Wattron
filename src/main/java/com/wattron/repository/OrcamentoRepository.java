package com.wattron.repository;

import com.wattron.model.Orcamento;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    @EntityGraph(attributePaths = {"itens", "endereco"})
    List<Orcamento> findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"itens", "endereco"})
    java.util.Optional<Orcamento> findByIdAndCliente_Usuario_EmailIgnoreCase(Long id, String email);
}
