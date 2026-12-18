package com.wattron.service;

import com.wattron.dto.PerfilForm;
import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PerfilClienteServiceTest {
 @Test void trocaSenhaSomenteComSenhaAtualValidaEAtualizaEmail(){
  var repo=mock(UsuarioRepository.class);var encoder=mock(PasswordEncoder.class);var user=new Usuario("Ana","ana@example.com","hash-antigo",Perfil.CLIENTE);
  when(repo.findByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.of(user));when(repo.existsByEmailIgnoreCaseAndIdNot(anyString(),any())).thenReturn(false);
  when(encoder.matches("atual","hash-antigo")).thenReturn(true);when(encoder.encode("senha-nova-123")).thenReturn("hash-novo");
  var f=new PerfilForm();f.setNome("Ana Silva");f.setEmail("ANA.NOVA@example.com");f.setSenhaAtual("atual");f.setNovaSenha("senha-nova-123");
  new PerfilClienteService(repo,encoder).atualizar("ana@example.com",f);
  assertEquals("ana.nova@example.com",user.getEmail());assertEquals("hash-novo",user.getSenhaHash());
 }
 @Test void rejeitaSenhaAtualIncorreta(){var repo=mock(UsuarioRepository.class);var encoder=mock(PasswordEncoder.class);var u=new Usuario("A","a@x.com","hash",Perfil.CLIENTE);when(repo.findByEmailIgnoreCase("a@x.com")).thenReturn(Optional.of(u));when(repo.existsByEmailIgnoreCaseAndIdNot(anyString(),any())).thenReturn(false);when(encoder.matches(anyString(),anyString())).thenReturn(false);var f=new PerfilForm();f.setNome("A");f.setEmail("a@x.com");f.setSenhaAtual("errada");f.setNovaSenha("senha-nova-123");assertThrows(IllegalArgumentException.class,()->new PerfilClienteService(repo,encoder).atualizar("a@x.com",f));}
}
