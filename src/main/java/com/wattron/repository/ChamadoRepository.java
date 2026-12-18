package com.wattron.repository;

import com.wattron.model.Chamado;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    @EntityGraph(attributePaths = {"equipamento", "respostas.autor"})
    List<Chamado> findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"equipamento", "respostas.autor"})
    Optional<Chamado> findByIdAndCliente_Usuario_EmailIgnoreCase(Long id, String email);

    @EntityGraph(attributePaths = {"cliente.usuario", "equipamento", "respostas.autor"})
    List<Chamado> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"cliente.usuario", "equipamento", "respostas.autor"})
    Optional<Chamado> findById(Long id);
}
