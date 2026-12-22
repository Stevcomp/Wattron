package com.wattron.service;

import com.wattron.dto.PerfilForm;
import com.wattron.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service public class PerfilClienteService {
    private final UsuarioRepository usuarios; private final PasswordEncoder encoder;
    public PerfilClienteService(UsuarioRepository usuarios, PasswordEncoder encoder){this.usuarios=usuarios;this.encoder=encoder;}
    @Transactional public void atualizar(String emailAtual, PerfilForm form){
        var usuario=usuarios.findByEmailIgnoreCase(emailAtual).orElseThrow();
        String email=form.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if(usuarios.existsByEmailIgnoreCaseAndIdNot(email,usuario.getId())) throw new EmailJaCadastradoException();
        boolean troca=form.getNovaSenha()!=null&&!form.getNovaSenha().isBlank();
        if (troca && form.getNovaSenha().length() < 10) throw new IllegalArgumentException("A nova senha deve ter pelo menos 10 caracteres.");
        if (troca && form.getNovaSenha().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) throw new IllegalArgumentException("A nova senha excede o limite de 72 bytes do BCrypt.");
        if(troca&&(form.getSenhaAtual()==null||!encoder.matches(form.getSenhaAtual(),usuario.getSenhaHash())))
            throw new IllegalArgumentException("A senha atual não confere.");
        usuario.atualizarDados(form.getNome().trim(),email);
        if(troca) usuario.alterarSenha(encoder.encode(form.getNovaSenha()));
    }
}
