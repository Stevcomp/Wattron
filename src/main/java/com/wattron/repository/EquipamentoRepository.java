package com.wattron.repository;

import com.wattron.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
    long countByAtivoTrue();
    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByAtivoTrueOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByAtivoTrueAndCategoria_AtivaTrueOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByAtivoTrueAndCategoriaSlugOrderByNomeAsc(String categoriaSlug);

    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByAtivoTrueAndCategoria_AtivaTrueAndCategoria_SlugOrderByNomeAsc(String categoriaSlug);

    @EntityGraph(attributePaths = "categoria")
    java.util.List<Equipamento> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    java.util.Optional<Equipamento> findByIdAndAtivoTrue(Long id);

    @EntityGraph(attributePaths = "categoria")
    java.util.Optional<Equipamento> findByIdAndAtivoTrueAndCategoria_AtivaTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Equipamento e join fetch e.categoria c where e.id = :id and e.ativo = true and c.ativa = true")
    java.util.Optional<Equipamento> findByIdAndAtivoTrueForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Equipamento e where e.id = :id")
    java.util.Optional<Equipamento> findByIdForUpdate(@Param("id") Long id);

    @Query(value = """
            SELECT GREATEST(e.quantidade_total
                - COALESCE((SELECT SUM(io.quantidade) FROM itens_orcamento io
                    JOIN orcamentos o ON o.id = io.orcamento_id
                    WHERE io.equipamento_id = e.id
                      AND o.data_inicio <= :fim AND o.data_fim >= :inicio
                      AND (o.status = 'APROVADO' OR (o.status = 'PENDENTE' AND o.reserva_expira_em > CURRENT_TIMESTAMP))
                      AND NOT EXISTS (SELECT 1 FROM locacoes l WHERE l.item_orcamento_id = io.id)), 0)
                - COALESCE((SELECT SUM(io.quantidade) FROM locacoes l
                    JOIN itens_orcamento io ON io.id = l.item_orcamento_id
                    WHERE io.equipamento_id = e.id AND l.status IN ('AGENDADA','EM_ANDAMENTO','ATRASADA','DEVOLUCAO_SOLICITADA')
                      AND l.data_inicio <= :fim
                      AND (l.status IN ('ATRASADA','DEVOLUCAO_SOLICITADA')
                           OR (l.status = 'EM_ANDAMENTO' AND l.data_fim_prevista < CURRENT_DATE)
                           OR l.data_fim_prevista >= :inicio)), 0)
                - COALESCE((SELECT SUM(m.quantidade) FROM manutencoes m
                    WHERE m.equipamento_id = e.id AND m.status IN ('AGENDADA','EM_ANDAMENTO')
                      AND m.inicio <= :fim
                      AND (m.status = 'EM_ANDAMENTO' OR m.previsao_fim >= :inicio)), 0), 0)
            FROM equipamentos e WHERE e.id = :equipamentoId
            """, nativeQuery = true)
    Integer calcularDisponibilidade(@Param("equipamentoId") Long equipamentoId,
                                    @Param("inicio") LocalDate inicio,
                                    @Param("fim") LocalDate fim);
}
