package com.wattron.controller;

import com.wattron.dto.EnderecoForm;
import com.wattron.dto.PerfilForm;
import com.wattron.service.PerfilClienteService;
import com.wattron.model.Endereco;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EnderecoRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AreaClienteController {
    private final ClienteRepository clientes;
    private final EnderecoRepository enderecos;
    private final PerfilClienteService perfilService;
    private final SecurityContextRepository securityContextRepository;

    public AreaClienteController(ClienteRepository clientes, EnderecoRepository enderecos, PerfilClienteService perfilService,
                                 SecurityContextRepository securityContextRepository) {
        this.clientes = clientes;
        this.enderecos = enderecos;
        this.perfilService = perfilService;
        this.securityContextRepository = securityContextRepository;
    }

    @org.springframework.web.bind.annotation.GetMapping("/cliente/perfil")
    public String perfil(Authentication auth, Model model) {
        var usuario=clientes.findByUsuario_EmailIgnoreCase(auth.getName()).orElseThrow().getUsuario();
        var form=new PerfilForm(); form.setNome(usuario.getNome()); form.setEmail(usuario.getEmail());
        model.addAttribute("form",form); return "cliente/perfil";
    }

    @PostMapping("/cliente/perfil")
    public String salvarPerfil(@Valid @ModelAttribute("form") PerfilForm form, BindingResult result, Authentication auth,
                               Model model, HttpServletRequest request, HttpServletResponse response) {
        if(result.hasErrors()){model.addAttribute("erro", "Revise os campos informados."); return "cliente/perfil";}
        try {
            perfilService.atualizar(auth.getName(), form);
            String emailAtualizado = form.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
            var novaAutenticacao = UsernamePasswordAuthenticationToken.authenticated(emailAtualizado, null, auth.getAuthorities());
            var contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(novaAutenticacao);
            SecurityContextHolder.setContext(contexto);
            securityContextRepository.saveContext(contexto, request, response);
            return "redirect:/cliente/perfil?salvo";
        }
        catch(IllegalArgumentException e){model.addAttribute("erro",e.getMessage()); return "cliente/perfil";}
    }

    @GetMapping("/cliente")
    public String inicio(Authentication autenticacao, Model model) {
        model.addAttribute("nome", autenticacao.getName());
        model.addAttribute("enderecos", enderecos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(autenticacao.getName()));
        return "cliente/inicio";
    }

    @GetMapping("/cliente/enderecos")
    public String enderecos(Authentication autenticacao, Model model) {
        prepararPaginaEnderecos(autenticacao, model);
        return "cliente/enderecos";
    }

    @PostMapping("/cliente/enderecos")
    public String salvarEndereco(@Valid @ModelAttribute("form") EnderecoForm form,
                                 BindingResult resultado, Authentication autenticacao, Model model) {
        if (resultado.hasErrors()) {
            prepararPaginaEnderecos(autenticacao, model);
            return "cliente/enderecos";
        }
        var cliente = clientes.findByUsuario_EmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new IllegalStateException("O perfil de cliente não está disponível."));
        enderecos.save(new Endereco(cliente, form.getApelido().trim(), form.getCep().trim(),
                form.getLogradouro().trim(), form.getNumero().trim(), blankToNull(form.getComplemento()),
                form.getBairro().trim(), form.getCidade().trim(), form.getEstado().trim().toUpperCase(java.util.Locale.ROOT)));
        return "redirect:/cliente/enderecos?salvo";
    }

    @PostMapping("/cliente/enderecos/{id}")
    public String editarEndereco(@org.springframework.web.bind.annotation.PathVariable Long id,
                                 @Valid @ModelAttribute("form") EnderecoForm form, BindingResult resultado,
                                 Authentication auth, Model model) {
        if (resultado.hasErrors()) { prepararPaginaEnderecos(auth,model); return "cliente/enderecos"; }
        var endereco=enderecos.findByIdAndCliente_Usuario_EmailIgnoreCase(id,auth.getName())
                .orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        endereco.atualizar(form.getApelido().trim(),form.getCep().trim(),form.getLogradouro().trim(),form.getNumero().trim(),blankToNull(form.getComplemento()),form.getBairro().trim(),form.getCidade().trim(),form.getEstado().trim().toUpperCase(java.util.Locale.ROOT));
        return "redirect:/cliente/enderecos?salvo";
    }

    private void prepararPaginaEnderecos(Authentication autenticacao, Model model) {
        model.addAttribute("form", new EnderecoForm());
        model.addAttribute("enderecos", enderecos.findAllByCliente_Usuario_EmailIgnoreCaseOrderByApelidoAsc(autenticacao.getName()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
