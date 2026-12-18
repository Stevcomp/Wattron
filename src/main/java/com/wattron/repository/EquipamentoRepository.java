package com.wattron.repository;

import com.wattron.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByAtivoTrueOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByAtivoTrueAndCategoriaSlugOrderByNomeAsc(String categoriaSlug);

    @EntityGraph(attributePaths = "categoria")
    java.util.Optional<Equipamento> findByIdAndAtivoTrue(Long id);
}
