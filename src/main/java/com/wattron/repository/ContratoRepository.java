package com.wattron.repository;

import com.wattron.model.Contrato;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {
    @EntityGraph(attributePaths = {"orcamento.cliente.usuario"})
    List<Contrato> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"orcamento.itens"})
    List<Contrato> findAllByOrcamento_Cliente_Usuario_EmailIgnoreCaseOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"orcamento", "locacoes.itemOrcamento"})
    Optional<Contrato> findByIdAndOrcamento_Cliente_Usuario_EmailIgnoreCase(Long id, String email);

    @EntityGraph(attributePaths = {"orcamento.cliente.usuario", "locacoes.itemOrcamento"})
    Optional<Contrato> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Contrato c where c.id = :id")
    Optional<Contrato> findByIdForUpdate(@Param("id") Long id);
    long countByStatusIn(java.util.Collection<com.wattron.model.StatusContrato> status);
}
