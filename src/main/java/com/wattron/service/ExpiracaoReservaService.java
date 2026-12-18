package com.wattron.service;
import com.wattron.repository.OrcamentoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class ExpiracaoReservaService {
 private final OrcamentoRepository repository;
 public ExpiracaoReservaService(OrcamentoRepository repository){this.repository=repository;}
 @Scheduled(fixedDelayString="${wattron.reservas.expiracao-ms:60000}") @Transactional
 public void expirar(){repository.expirarReservas(java.time.LocalDateTime.now());}
}
