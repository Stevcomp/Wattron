package com.wattron.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class BootstrapAdminRunnerTest {
    @Mock private UsuarioRepository usuarios;
    @Mock private PasswordEncoder encoder;

    @Test
    void criaAdminInicialComHashSomenteQuandoNaoHaAdminAtivo() throws Exception {
        when(usuarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR)).thenReturn(0L);
        when(usuarios.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.empty());
        when(encoder.encode("uma-senha-forte-de-16" )).thenReturn("$2a$12$hash-gerado");
        var runner = new BootstrapAdminRunner(usuarios, encoder, " Admin Inicial ", " ADMIN@EXAMPLE.COM ", "uma-senha-forte-de-16");

        runner.run(new DefaultApplicationArguments(new String[0]));

        var conta = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(conta.capture());
        assertEquals("Admin Inicial", conta.getValue().getNome());
        assertEquals("admin@example.com", conta.getValue().getEmail());
        assertEquals("$2a$12$hash-gerado", conta.getValue().getSenhaHash());
        assertEquals(Perfil.ADMINISTRADOR, conta.getValue().getPerfil());
    }

    @Test
    void naoCriaContaQuandoJaExisteAdministradorAtivo() throws Exception {
        when(usuarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR)).thenReturn(1L);
        var runner = new BootstrapAdminRunner(usuarios, encoder, "Admin", "admin@example.com", "uma-senha-forte-de-16");

        runner.run(new DefaultApplicationArguments(new String[0]));

        verify(usuarios, never()).findByEmailIgnoreCase(any());
        verify(usuarios, never()).save(any());
        verify(encoder, never()).encode(any());
    }

    @Test
    void rejeitaConfiguracaoParcialEContaExistente() {
        var parcial = new BootstrapAdminRunner(usuarios, encoder, "Admin", "", "uma-senha-forte-de-16");
        assertThrows(IllegalStateException.class, () -> parcial.run(new DefaultApplicationArguments(new String[0])));

        when(usuarios.countByPerfilAndAtivoTrue(Perfil.ADMINISTRADOR)).thenReturn(0L);
        when(usuarios.findByEmailIgnoreCase("admin@example.com"))
                .thenReturn(Optional.of(new Usuario("Cliente", "admin@example.com", "hash", Perfil.CLIENTE)));
        var duplicado = new BootstrapAdminRunner(usuarios, encoder, "Admin", "admin@example.com", "uma-senha-forte-de-16");
        assertThrows(IllegalStateException.class, () -> duplicado.run(new DefaultApplicationArguments(new String[0])));
        verify(usuarios, never()).save(any());
    }

    @Test
    void naoArmazenaSenhaComMaisDeSetentaEDoisBytes() {
        var runner = new BootstrapAdminRunner(usuarios, encoder, "Admin", "admin@example.com", "á".repeat(37));
        assertThrows(IllegalStateException.class, () -> runner.run(new DefaultApplicationArguments(new String[0])));
        verify(usuarios, never()).save(any());
    }
}
