package com.wattron.repository;

import com.wattron.model.Cliente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"usuario"})
    Optional<Cliente> findByUsuario_EmailIgnoreCase(String email);
}
