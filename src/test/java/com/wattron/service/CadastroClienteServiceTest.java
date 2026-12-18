package com.wattron.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wattron.dto.CadastroClienteForm;
import com.wattron.model.Cliente;
import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class CadastroClienteServiceTest {
    @Mock private UsuarioRepository usuarios;
    @Mock private ClienteRepository clientes;
    @Mock private PasswordEncoder passwordEncoder;
    private CadastroClienteService service;

    @BeforeEach
    void preparar() {
        service = new CadastroClienteService(usuarios, clientes, passwordEncoder);
    }

    @Test
    void normalizaEmailEGravaSomenteHashDaSenha() {
        var form = new CadastroClienteForm();
        form.setNome("  Alice Silva  ");
        form.setEmail(" ALICE@EXAMPLE.COM ");
        form.setSenha("senha-segura-123");
        form.setDocumento("123.456.789-00");
        form.setTelefone("11999990000");
        when(usuarios.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha-segura-123")).thenReturn("bcrypt-hash");

        service.cadastrar(form);

        var usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(usuarioCaptor.capture());
        assertEquals("Alice Silva", usuarioCaptor.getValue().getNome());
        assertEquals("alice@example.com", usuarioCaptor.getValue().getEmail());
        assertEquals("bcrypt-hash", usuarioCaptor.getValue().getSenhaHash());
        assertEquals(Perfil.CLIENTE, usuarioCaptor.getValue().getPerfil());
        var clienteCaptor = ArgumentCaptor.forClass(Cliente.class);
        verify(clientes).save(clienteCaptor.capture());
        assertEquals("12345678900", clienteCaptor.getValue().getDocumento());
    }

    @Test
    void rejeitaEmailExistenteSemCriarUsuario() {
        var form = new CadastroClienteForm();
        form.setEmail("ja@existe.com");
        when(usuarios.findByEmailIgnoreCase("ja@existe.com")).thenReturn(Optional.of(
                new Usuario("Existente", "ja@existe.com", "hash", Perfil.CLIENTE)));

        assertThrows(EmailJaCadastradoException.class, () -> service.cadastrar(form));

        verify(usuarios, never()).save(any());
        verify(clientes, never()).save(any());
    }
}
