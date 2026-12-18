package com.wattron.service;

import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BootstrapAdminRunner implements ApplicationRunner {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final String nome;
    private final String email;
    private final String senha;

    public BootstrapAdminRunner(UsuarioRepository usuarios, PasswordEncoder passwordEncoder,
                                @Value("${wattron.bootstrap-admin.name:}") String nome,
                                @Value("${wattron.bootstrap-admin.email:}") String email,
                                @Value("${wattron.bootstrap-admin.password:}") String senha) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        boolean qualquerCampo = naoVazio(nome) || naoVazio(email) || naoVazio(senha);
        if (!qualquerCampo) return;
        if (!naoVazio(nome) || !naoVazio(email) || !naoVazio(senha)) {
            throw new IllegalStateException("Configure os três valores WATTRON_BOOTSTRAP_ADMIN_* ou deixe todos vazios.");
        }

        String nomeNormalizado = nome.trim();
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        validarCredenciais(nomeNormalizado, emailNormalizado, senha);

        if (usuarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR) > 0) return;
        if (usuarios.findByEmailIgnoreCase(emailNormalizado).isPresent()) {
            throw new IllegalStateException("O e-mail de bootstrap já pertence a uma conta. Use outro e-mail ou reative a conta existente.");
        }
        usuarios.save(new Usuario(nomeNormalizado, emailNormalizado, passwordEncoder.encode(senha), Perfil.ADMINISTRADOR));
    }

    private void validarCredenciais(String nome, String email, String senha) {
        if (nome.length() > 120) throw new IllegalStateException("O nome inicial do administrador deve ter até 120 caracteres.");
        if (email.length() > 254 || email.indexOf('@') < 1 || email.lastIndexOf('.') < email.indexOf('@') + 2
                || email.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalStateException("Configure um e-mail válido para o administrador inicial.");
        }
        int senhaBytes = senha.getBytes(StandardCharsets.UTF_8).length;
        if (senha.length() < 16 || senhaBytes > 72) {
            throw new IllegalStateException("A senha inicial deve ter ao menos 16 caracteres e no máximo 72 bytes em UTF-8.");
        }
    }

    private boolean naoVazio(String value) {
        return value != null && !value.isBlank();
    }
}
