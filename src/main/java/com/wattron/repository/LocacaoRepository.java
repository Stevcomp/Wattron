package com.wattron.repository;
import com.wattron.model.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
public interface LocacaoRepository extends JpaRepository<Locacao,Long>{
 @EntityGraph(attributePaths={"contrato.orcamento.cliente.usuario","itemOrcamento"}) List<Locacao> findAllByOrderByIdDesc();
 long countByStatusIn(java.util.Collection<com.wattron.model.StatusLocacao> status);
}
