package com.wattron.service;

import com.wattron.dto.CadastroClienteForm;
import com.wattron.model.Cliente;
import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastroClienteService {
    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final PasswordEncoder passwordEncoder;

    public CadastroClienteService(UsuarioRepository usuarios, ClienteRepository clientes, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void cadastrar(CadastroClienteForm form) {
        String email = form.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (usuarios.findByEmailIgnoreCase(email).isPresent()) {
            throw new EmailJaCadastradoException();
        }
        Usuario usuario = usuarios.save(new Usuario(form.getNome().trim(), email,
                passwordEncoder.encode(form.getSenha()), Perfil.CLIENTE));
        String documento = form.getDocumento() == null || form.getDocumento().isBlank()
                ? null : form.getDocumento().replaceAll("\\D", "");
        clientes.save(new Cliente(usuario, documento, form.getTelefone()));
    }
}
