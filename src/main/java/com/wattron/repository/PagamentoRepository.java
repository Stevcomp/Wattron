package com.wattron.repository;

import com.wattron.model.Pagamento;
import com.wattron.model.StatusPagamento;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    long countByContrato_IdInAndStatus(java.util.Collection<Long> contratoIds, StatusPagamento status);
    boolean existsByContrato_IdAndStatus(Long contratoId, StatusPagamento status);
    Optional<Pagamento> findFirstByContrato_IdOrderByIdDesc(Long contratoId);
    @org.springframework.data.jpa.repository.Query("select coalesce(sum(p.valor),0) from Pagamento p where p.status=com.wattron.model.StatusPagamento.CONFIRMADO and p.id=(select min(p2.id) from Pagamento p2 where p2.contrato.id=p.contrato.id and p2.status=com.wattron.model.StatusPagamento.CONFIRMADO)")
    java.math.BigDecimal receitaConfirmada();
    @org.springframework.data.jpa.repository.Query("select coalesce(sum(p.valor),0) from Pagamento p where p.status=com.wattron.model.StatusPagamento.PENDENTE")
    java.math.BigDecimal totalPendente();
    @org.springframework.data.jpa.repository.Query("select coalesce(sum(p.valor),0) from Pagamento p where p.status=com.wattron.model.StatusPagamento.CONFIRMADO and p.confirmadoEm >= :inicio and p.confirmadoEm < :fim and p.id=(select min(p2.id) from Pagamento p2 where p2.contrato.id=p.contrato.id and p2.status=com.wattron.model.StatusPagamento.CONFIRMADO)")
    java.math.BigDecimal receitaEntre(@org.springframework.data.repository.query.Param("inicio") java.time.LocalDateTime inicio,@org.springframework.data.repository.query.Param("fim") java.time.LocalDateTime fim);
    @org.springframework.data.jpa.repository.Query("select count(distinct p.contrato.id) from Pagamento p where p.status=com.wattron.model.StatusPagamento.CONFIRMADO")
    long contratosPagos();
    @org.springframework.data.jpa.repository.Query("select function('year',p.confirmadoEm),function('month',p.confirmadoEm),sum(p.valor) from Pagamento p where p.status=com.wattron.model.StatusPagamento.CONFIRMADO and p.confirmadoEm >= :inicio and p.id=(select min(p2.id) from Pagamento p2 where p2.contrato.id=p.contrato.id and p2.status=com.wattron.model.StatusPagamento.CONFIRMADO) group by function('year',p.confirmadoEm),function('month',p.confirmadoEm)")
    java.util.List<Object[]> receitaMensal(@org.springframework.data.repository.query.Param("inicio") java.time.LocalDateTime inicio);
}
