package com.wattron.repository;

import com.wattron.model.Categoria;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findBySlugAndAtivaTrue(String slug);
    java.util.List<Categoria> findAllByAtivaTrueOrderByNomeAsc();
    java.util.List<Categoria> findAllByOrderByNomeAsc();
    boolean existsByNomeIgnoreCase(String nome);
    boolean existsBySlugIgnoreCase(String slug);
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);
}
