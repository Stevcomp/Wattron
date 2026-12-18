package com.wattron.repository;

import com.wattron.model.Endereco;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnderecoRepository extends JpaRepository<Endereco, Long> {
    List<Endereco> findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(String email);
}
