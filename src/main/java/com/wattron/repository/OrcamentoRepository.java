package com.wattron.repository;

import com.wattron.model.Orcamento;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    @EntityGraph(attributePaths = {"itens", "endereco"})
    List<Orcamento> findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"itens", "endereco"})
    java.util.Optional<Orcamento> findByIdAndCliente_Usuario_EmailIgnoreCase(Long id, String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Orcamento o where o.id = :id")
    java.util.Optional<Orcamento> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"cliente.usuario", "itens"})
    List<Orcamento> findAllByStatusOrderByIdAsc(com.wattron.model.StatusOrcamento status);
    long countByStatus(com.wattron.model.StatusOrcamento status);
    @org.springframework.data.jpa.repository.Modifying
    @Query("update Orcamento o set o.status = com.wattron.model.StatusOrcamento.EXPIRADO, o.reservaExpiraEm = null where o.status = com.wattron.model.StatusOrcamento.PENDENTE and o.reservaExpiraEm <= :agora")
    int expirarReservas(@Param("agora") java.time.LocalDateTime agora);
}
