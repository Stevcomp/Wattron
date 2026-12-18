package com.wattron.repository;

import com.wattron.model.Pagamento;
import com.wattron.model.StatusPagamento;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    boolean existsByContrato_IdAndStatus(Long contratoId, StatusPagamento status);
    Optional<Pagamento> findFirstByContrato_IdOrderByIdDesc(Long contratoId);
}
