package com.wattron.repository;
import com.wattron.model.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
public interface LocacaoRepository extends JpaRepository<Locacao,Long>{
 @EntityGraph(attributePaths={"contrato.orcamento.cliente.usuario","itemOrcamento"}) List<Locacao> findAllByOrderByIdDesc();
 long countByStatusIn(java.util.Collection<com.wattron.model.StatusLocacao> status);
 @org.springframework.data.jpa.repository.Query("select coalesce(sum(l.itemOrcamento.quantidade), 0) from Locacao l where l.status in :status")
 long sumQuantidadeByStatusIn(@org.springframework.data.repository.query.Param("status") java.util.Collection<com.wattron.model.StatusLocacao> status);
}
