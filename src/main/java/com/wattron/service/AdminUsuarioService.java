package com.wattron.service;

import com.wattron.model.Cliente;
import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUsuarioService {
    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;

    public AdminUsuarioService(UsuarioRepository usuarios, ClienteRepository clientes) {
        this.usuarios = usuarios;
        this.clientes = clientes;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAllByOrderByNomeAsc();
    }

    @Transactional
    public Usuario alterarStatus(Long id, String emailAtual) {
        bloquearAdministradoresAtivos();
        var usuario = obterParaAtualizacao(id);
        if (usuario.getEmail().equalsIgnoreCase(emailAtual)) {
            throw new IllegalStateException("Não é possível desativar ou reativar a própria conta por esta tela.");
        }
        if (usuario.getPerfil() == Perfil.ADMINISTRADOR && usuario.isAtivo()
                && usuarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR) <= 1) {
            throw new IllegalStateException("Mantenha pelo menos um administrador ativo.");
        }
        usuario.definirAtivo(!usuario.isAtivo());
        return usuario;
    }

    @Transactional
    public Usuario alterarPerfil(Long id, Perfil perfil, String emailAtual) {
        if (perfil == null) throw new IllegalArgumentException("Selecione um perfil válido.");
        bloquearAdministradoresAtivos();
        var usuario = obterParaAtualizacao(id);
        if (usuario.getEmail().equalsIgnoreCase(emailAtual)) {
            throw new IllegalStateException("Não é possível alterar o próprio perfil por esta tela.");
        }
        if (usuario.isAtivo() && usuario.getPerfil() == Perfil.ADMINISTRADOR && perfil != Perfil.ADMINISTRADOR
                && usuarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR) <= 1) {
            throw new IllegalStateException("Mantenha pelo menos um administrador ativo.");
        }
        if (perfil == Perfil.CLIENTE && !clientes.existsById(usuario.getId())) {
            clientes.save(new Cliente(usuario, null, null));
        }
        usuario.alterarPerfil(perfil);
        return usuario;
    }

    private Usuario obterParaAtualizacao(Long id) {
        return usuarios.findByIdParaAtualizacao(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    private void bloquearAdministradoresAtivos() {
        usuarios.findAdministradoresAtivosParaAtualizacao(Perfil.ADMINISTRADOR);
    }
}
