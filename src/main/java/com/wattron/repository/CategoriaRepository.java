package com.wattron.repository;

import com.wattron.model.Categoria;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findBySlugAndAtivaTrue(String slug);
    java.util.List<Categoria> findAllByAtivaTrueOrderByNomeAsc();
}
