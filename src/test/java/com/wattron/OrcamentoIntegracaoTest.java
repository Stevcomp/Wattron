package com.wattron;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.wattron.dto.SolicitacaoOrcamentoForm;
import com.wattron.dto.ChamadoForm;
import com.wattron.dto.CategoriaForm;
import com.wattron.dto.EquipamentoForm;
import com.wattron.dto.ManutencaoForm;
import com.wattron.model.Categoria;
import com.wattron.model.Cliente;
import com.wattron.model.Endereco;
import com.wattron.model.Equipamento;
import com.wattron.model.Perfil;
import com.wattron.model.Usuario;
import com.wattron.model.MetodoPagamento;
import com.wattron.model.Chamado;
import com.wattron.model.StatusChamado;
import com.wattron.model.StatusManutencao;
import com.wattron.model.StatusContrato;
import com.wattron.model.StatusLocacao;
import com.wattron.model.StatusPagamento;
import com.wattron.repository.CategoriaRepository;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EnderecoRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.UsuarioRepository;
import com.wattron.service.SolicitacaoOrcamentoService;
import com.wattron.service.ContratoService;
import com.wattron.service.PagamentoSimuladoService;
import com.wattron.service.ChamadoService;
import com.wattron.service.AdminCatalogoService;
import com.wattron.service.AdminManutencaoService;
import com.wattron.service.AdminUsuarioService;
import com.wattron.service.UsuarioDetailsService;
import com.wattron.repository.ChamadoRepository;
import com.wattron.repository.ContratoRepository;
import com.wattron.repository.PagamentoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:wattron;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false",
})
@Transactional
class OrcamentoIntegracaoTest {
    @Autowired private CategoriaRepository categorias;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private ClienteRepository clientes;
    @Autowired private EnderecoRepository enderecos;
    @Autowired private EquipamentoRepository equipamentos;
    @Autowired private SolicitacaoOrcamentoService solicitacoes;
    @Autowired private ContratoService contratoService;
    @Autowired private PagamentoSimuladoService pagamentoService;
    @Autowired private ChamadoService chamadoService;
    @Autowired private AdminCatalogoService adminCatalogo;
    @Autowired private AdminManutencaoService adminManutencao;
    @Autowired private AdminUsuarioService adminUsuarios;
    @Autowired private UsuarioDetailsService usuarioDetails;
    @Autowired private ChamadoRepository chamados;
    @Autowired private ContratoRepository contratos;
    @Autowired private PagamentoRepository pagamentos;
    @Autowired private WebApplicationContext webContext;
    private MockMvc mvc;

    @BeforeEach
    void prepararMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(webContext).apply(springSecurity()).build();
    }

    private Equipamento equipamento;
    private Endereco endereco;

    @BeforeEach
    void prepararDados() {
        var categoria = categorias.save(new Categoria("Terraplanagem", "terraplanagem", "Equipamentos de solo"));
        var usuario = usuarios.save(new Usuario("Cliente Demo", "cliente@example.com", "hash", Perfil.CLIENTE));
        var cliente = clientes.save(new Cliente(usuario, null, "11999990000"));
        endereco = enderecos.save(new Endereco(cliente, "Obra", "01001-000", "Rua A", "10",
                null, "Centro", "São Paulo", "SP"));
        equipamento = equipamentos.save(new Equipamento(categoria, "Escavadeira", "Demo", "EX-200",
                "Máquina para demonstração", new BigDecimal("100.00"), 2));
    }

    @Test
    void consultaDisponibilidadeELancaReservaAoCriarOrcamento() {
        var inicio = LocalDate.now().plusDays(1);
        var fim = inicio.plusDays(1);
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), inicio, fim));

        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(equipamento.getId());
        form.setEnderecoId(endereco.getId());
        form.setDataInicio(inicio);
        form.setDataFim(fim);
        form.setQuantidade(1);
        var quote = solicitacoes.solicitar("cliente@example.com", form);

        assertEquals(new BigDecimal("200.00"), quote.getTotal());
        assertEquals(1, equipamentos.calcularDisponibilidade(equipamento.getId(), inicio, fim));
    }

    @Test
    void aprovaOrcamentoCriaContratoELocacaoEPermitePagamentoDemo() {
        var inicio = LocalDate.now().plusDays(1);
        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(equipamento.getId());
        form.setEnderecoId(endereco.getId());
        form.setDataInicio(inicio);
        form.setDataFim(inicio.plusDays(1));
        form.setQuantidade(1);
        var orcamento = solicitacoes.solicitar("cliente@example.com", form);

        var contrato = contratoService.aprovarOrcamento(orcamento.getId());
        var pagamento = pagamentoService.pagar("cliente@example.com", contrato.getId(), MetodoPagamento.PIX_SIMULADO);

        assertEquals(1, contrato.getLocacoes().size());
        assertEquals(MetodoPagamento.PIX_SIMULADO, pagamento.getMetodo());
        assertEquals("CONFIRMADO", pagamento.getStatus().name());
    }

    @Test
    void publicaInicioCatalogoEDetalheComThymeleaf() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(content().string(containsString("Wattron")));
        mvc.perform(get("/catalogo"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/catalogo"))
                .andExpect(content().string(containsString("Escavadeira")));
        mvc.perform(get("/catalogo/" + equipamento.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("public/equipamento"))
                .andExpect(content().string(containsString("Solicitar orçamento")));
    }

    @Test
    void cadastroDevolveErroDeCampoParaSenhaUnicodeAcimaDoLimiteDoBcrypt() throws Exception {
        mvc.perform(post("/cadastro").with(csrf())
                        .param("nome", "Cliente Unicode")
                        .param("email", "unicode@example.com")
                        .param("senha", "😀".repeat(19)))
                .andExpect(status().isOk())
                .andExpect(view().name("public/cadastro"))
                .andExpect(content().string(containsString("72 bytes em UTF-8")));
    }

    @Test
    void chamadoEPrivadoDoClienteERecebeRespostaDaEquipe() {
        var form = new ChamadoForm();
        form.setAssunto("Dúvida de operação");
        form.setDescricao("Preciso de ajuda com o equipamento.");
        form.setEquipamentoId(equipamento.getId());
        var chamado = chamadoService.abrir("cliente@example.com", form);
        var admin = usuarios.save(new Usuario("Admin Demo", "admin@example.com", "hash", Perfil.ADMINISTRADOR));

        chamadoService.responderAdministrador(chamado.getId(), admin.getEmail(), "Vamos ajudar você.");

        assertEquals(StatusChamado.RESPONDIDO, chamado.getStatus());
        assertEquals(1, chamado.getRespostas().size());
        assertEquals("Admin Demo", chamado.getRespostas().getFirst().getAutor().getNome());
        assertEquals(0, chamados.findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc("outra@example.com").size());
        try {
            mvc.perform(get("/cliente/chamados/" + chamado.getId())
                            .with(user("cliente@example.com").roles("CLIENTE")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view().name("cliente/chamado-detalhe"));
            mvc.perform(get("/admin/chamados/" + chamado.getId())
                            .with(user("admin@example.com").roles("ADMINISTRADOR")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view().name("admin/chamado-detalhe"));
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void renderizaPaginasDeSuporteParaOsPapeisAutorizados() throws Exception {
        mvc.perform(get("/cliente/chamados").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(view().name("cliente/chamados"));
        mvc.perform(get("/admin/chamados").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/chamados"));
    }

    @Test
    void gestaoDoCatalogoValidaFormulariosESoftDeleteCategorias() throws Exception {
        mvc.perform(get("/admin/catalogo").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/catalogo"))
                .andExpect(content().string(containsString("Escavadeira")));
        mvc.perform(get("/admin/categorias/nova").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categoria-formulario"));
        mvc.perform(get("/admin/equipamentos/novo").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/equipamento-formulario"));

        var categoriaForm = new CategoriaForm();
        categoriaForm.setNome("Medição Industrial");
        categoriaForm.setDescricao("Instrumentos de demonstração");
        var categoria = adminCatalogo.salvarCategoria(null, categoriaForm);
        assertEquals("medicao-industrial", categoria.getSlug());

        var equipamentoForm = new EquipamentoForm();
        equipamentoForm.setCategoriaId(categoria.getId());
        equipamentoForm.setNome("Medidor Demo");
        equipamentoForm.setMarca("Wattron");
        equipamentoForm.setModelo("MD-1");
        equipamentoForm.setDescricao("Equipamento de teste");
        equipamentoForm.setImagemUrl("/images/medidor.jpg");
        equipamentoForm.setValorDiaria(new BigDecimal("45.50"));
        equipamentoForm.setQuantidadeTotal(3);
        var cadastrado = adminCatalogo.salvarEquipamento(null, equipamentoForm);
        assertEquals("/images/medidor.jpg", cadastrado.getImagemUrl());

        adminCatalogo.alterarStatusCategoria(categoria.getId());
        assertEquals(1, equipamentos.findAllByAtivoTrueAndCategoria_AtivaTrueOrderByNomeAsc().size());
        adminCatalogo.alterarStatusCategoria(categoria.getId());
        assertEquals(2, equipamentos.findAllByAtivoTrueAndCategoria_AtivaTrueOrderByNomeAsc().size());

        adminCatalogo.alterarStatusEquipamento(cadastrado.getId());
        assertEquals(1, equipamentos.findAllByAtivoTrueAndCategoria_AtivaTrueOrderByNomeAsc().size());
    }

    @Test
    void administradorPodeCriarCategoriaPelaTelaEClienteNaoPodeAcessarGestao() throws Exception {
        mvc.perform(get("/admin/catalogo").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/categorias").with(user("admin@example.com").roles("ADMINISTRADOR"))
                        .param("nome", "Sem CSRF"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/categorias").with(user("admin@example.com").roles("ADMINISTRADOR")).with(csrf())
                        .param("nome", "Soldagem")
                        .param("descricao", "Equipamentos de solda"))
                .andExpect(status().is3xxRedirection());
        assertEquals("soldagem", categorias.findBySlugAndAtivaTrue("soldagem").orElseThrow().getSlug());
    }

    @Test
    void manutencaoReservaEstoqueAcompanhaEstadosELiberaUnidadesAoConcluir() throws Exception {
        mvc.perform(get("/admin/manutencoes").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/manutencoes"));
        mvc.perform(get("/admin/manutencoes/nova").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/manutencao-formulario"));
        mvc.perform(get("/admin/manutencoes").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isForbidden());

        var form = new ManutencaoForm();
        form.setEquipamentoId(equipamento.getId());
        form.setQuantidade(1);
        form.setMotivo("Revisão preventiva");
        form.setObservacoes("Verificar conexões elétricas");
        form.setInicio(LocalDate.now());
        form.setPrevisaoFim(LocalDate.now().plusDays(1));
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getInicio(), form.getPrevisaoFim()));

        var manutencao = adminManutencao.agendar(form);
        assertEquals(1, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getInicio(), form.getPrevisaoFim()));
        var conflito = new ManutencaoForm();
        conflito.setEquipamentoId(equipamento.getId());
        conflito.setQuantidade(2);
        conflito.setMotivo("Conflito de estoque");
        conflito.setInicio(form.getInicio());
        conflito.setPrevisaoFim(form.getPrevisaoFim());
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> adminManutencao.agendar(conflito));

        adminManutencao.iniciar(manutencao.getId());
        assertEquals(StatusManutencao.EM_ANDAMENTO, manutencao.getStatus());
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> adminManutencao.cancelar(manutencao.getId()));
        adminManutencao.concluir(manutencao.getId());
        assertEquals(StatusManutencao.CONCLUIDA, manutencao.getStatus());
        assertEquals(LocalDate.now(), manutencao.getConcluidaEm());
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getInicio(), form.getPrevisaoFim()));
    }

    @Test
    void contratoIniciaComPagamentoRegistraDevolucaoEEncerraLocacao() throws Exception {
        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(equipamento.getId());
        form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now());
        form.setDataFim(LocalDate.now().plusDays(2));
        form.setQuantidade(1);
        var orcamento = solicitacoes.solicitar("cliente@example.com", form);
        var contrato = contratoService.aprovarOrcamento(orcamento.getId());
        pagamentoService.pagar("cliente@example.com", contrato.getId(), MetodoPagamento.PIX_SIMULADO);
        mvc.perform(get("/admin/contratos").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/contratos"))
                .andExpect(content().string(containsString(contrato.getNumero())));
        mvc.perform(get("/admin/contratos/" + contrato.getId()).with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/contrato-detalhe"));

        var emAndamento = contratoService.iniciar(contrato.getId());
        assertEquals(StatusContrato.EM_ANDAMENTO, emAndamento.getStatus());
        assertEquals(StatusLocacao.EM_ANDAMENTO, emAndamento.getLocacoes().getFirst().getStatus());
        assertEquals(1, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getDataInicio(), form.getDataFim()));

        var solicitacao = contratoService.solicitarDevolucao("cliente@example.com", contrato.getId(), contrato.getLocacoes().getFirst().getId());
        assertEquals(StatusLocacao.DEVOLUCAO_SOLICITADA, solicitacao.getLocacoes().getFirst().getStatus());
        var encerrado = contratoService.devolver(contrato.getId(), contrato.getLocacoes().getFirst().getId());
        assertEquals(StatusContrato.ENCERRADO, encerrado.getStatus());
        assertEquals(StatusLocacao.ENCERRADA, encerrado.getLocacoes().getFirst().getStatus());
        assertEquals(LocalDate.now(), encerrado.getLocacoes().getFirst().getDataDevolucao());
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getDataInicio(), form.getDataFim()));
    }

    @Test
    void cancelarContratoAgendadoEstornaPagamentoESoltaReserva() {
        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(equipamento.getId());
        form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now().plusDays(1));
        form.setDataFim(LocalDate.now().plusDays(2));
        form.setQuantidade(1);
        var orcamento = solicitacoes.solicitar("cliente@example.com", form);
        var contrato = contratoService.aprovarOrcamento(orcamento.getId());
        pagamentoService.pagar("cliente@example.com", contrato.getId(), MetodoPagamento.PIX_SIMULADO);

        var cancelado = contratoService.cancelar(contrato.getId());

        assertEquals(StatusContrato.CANCELADO, cancelado.getStatus());
        assertEquals(StatusLocacao.CANCELADA, cancelado.getLocacoes().getFirst().getStatus());
        assertEquals(StatusPagamento.ESTORNADO, pagamentos.findFirstByContrato_IdOrderByIdDesc(contrato.getId()).orElseThrow().getStatus());
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getDataInicio(), form.getDataFim()));
    }

    @Test
    void painelAdminGerenciaPerfisESuspensaoSemBloquearUltimoAdministrador() throws Exception {
        var admin = usuarios.save(new Usuario("Admin Principal", "admin@example.com", "hash", Perfil.ADMINISTRADOR));
        var outroAdmin = usuarios.save(new Usuario("Admin Secundário", "segundo-admin@example.com", "hash", Perfil.ADMINISTRADOR));

        mvc.perform(get("/").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/admin"));
        mvc.perform(get("/admin").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/inicio"));
        mvc.perform(get("/admin/usuarios").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/usuarios"))
                .andExpect(content().string(containsString("segundo-admin@example.com")));
        mvc.perform(get("/admin/usuarios").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/cliente/chamados").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isForbidden());

        mvc.perform(post("/admin/usuarios/" + outroAdmin.getId() + "/perfil")
                        .with(user("admin@example.com").roles("ADMINISTRADOR")).with(csrf())
                        .param("perfil", "CLIENTE"))
                .andExpect(status().is3xxRedirection());
        assertEquals(Perfil.CLIENTE, usuarios.findByEmailIgnoreCase(outroAdmin.getEmail()).orElseThrow().getPerfil());
        assertEquals(true, clientes.existsById(outroAdmin.getId()));

        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> adminUsuarios.alterarPerfil(admin.getId(), Perfil.CLIENTE, "operador@example.com"));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> adminUsuarios.alterarStatus(admin.getId(), admin.getEmail()));

        adminUsuarios.alterarStatus(outroAdmin.getId(), admin.getEmail());
        assertEquals(false, usuarioDetails.loadUserByUsername(outroAdmin.getEmail()).isEnabled());
        adminUsuarios.alterarStatus(outroAdmin.getId(), admin.getEmail());
        assertEquals(true, usuarioDetails.loadUserByUsername(outroAdmin.getEmail()).isEnabled());
    }
}
