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
import com.wattron.repository.OrcamentoRepository;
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
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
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
    @Autowired private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @Autowired private ChamadoRepository chamados;
    @Autowired private ContratoRepository contratos;
    @Autowired private PagamentoRepository pagamentos;
    @Autowired private OrcamentoRepository orcamentos;
    @Autowired private EntityManager entityManager;
    @Autowired private com.wattron.service.ExpiracaoReservaService expiracaoReservas;
    @Autowired private com.wattron.repository.ManutencaoRepository manutencoes;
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
    void paginacaoDoCatalogoMantemSomenteOsResultadosDaPagina() throws Exception {
        var categoria = equipamento.getCategoria();
        for (int i = 0; i < 10; i++) {
            equipamentos.save(new Equipamento(categoria, "Equipamento extra " + i, "Demo", "EX-" + i,
                    "Equipamento de teste", new BigDecimal("100.00"), 1));
        }

        var resultado = mvc.perform(get("/catalogo").param("pagina", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/catalogo"))
                .andReturn();

        assertEquals(11, resultado.getModelAndView().getModel().get("totalResultados"));
        assertEquals(2, ((java.util.List<?>) resultado.getModelAndView().getModel().get("equipamentos")).size());
    }

    @Test
    void faviconDaWattronEstaDisponivelParaVisitantesComTipoDeConteudoCorreto() throws Exception {
        mvc.perform(get("/favicon.svg"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("image/svg+xml")));
        mvc.perform(get("/favicon-32x32.png"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG));
        mvc.perform(get("/favicon.ico"))
                .andExpect(status().isOk());
        mvc.perform(get("/apple-touch-icon.png"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG));
    }
    @Test
    void disponibilidadeSubtraiUmaUnicaVezLocacoesReservasEManutencoes() {
        var equipamentoDez = equipamentos.save(new Equipamento(equipamento.getCategoria(), "Plataforma 10", "Demo", "PL-10",
                "Teste de disponibilidade", new BigDecimal("100.00"), 10));
        var inicio = LocalDate.now();
        var fim = inicio.plusDays(2);

        var formAluguel = new SolicitacaoOrcamentoForm();
        formAluguel.setEquipamentoId(equipamentoDez.getId());
        formAluguel.setEnderecoId(endereco.getId());
        formAluguel.setDataInicio(inicio);
        formAluguel.setDataFim(fim);
        formAluguel.setQuantidade(3);
        var orcamentoAluguel = solicitacoes.solicitar("cliente@example.com", formAluguel);
        var contrato = contratoService.aprovarOrcamento(orcamentoAluguel.getId());
        pagamentoService.pagar("cliente@example.com", contrato.getId(), MetodoPagamento.PIX_SIMULADO);
        contratoService.iniciar(contrato.getId());

        var formReserva = new SolicitacaoOrcamentoForm();
        formReserva.setEquipamentoId(equipamentoDez.getId());
        formReserva.setEnderecoId(endereco.getId());
        formReserva.setDataInicio(inicio);
        formReserva.setDataFim(fim);
        formReserva.setQuantidade(2);
        solicitacoes.solicitar("cliente@example.com", formReserva);

        var formManutencao = new ManutencaoForm();
        formManutencao.setEquipamentoId(equipamentoDez.getId());
        formManutencao.setQuantidade(1);
        formManutencao.setMotivo("Revisão preventiva");
        formManutencao.setInicio(inicio);
        formManutencao.setPrevisaoFim(fim);
        adminManutencao.agendar(formManutencao);

        assertEquals(4, equipamentos.calcularDisponibilidade(equipamentoDez.getId(), inicio, fim));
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
        assertEquals(StatusChamado.ENCERRADO, chamadoService.encerrar(chamado.getId()).getStatus());
        assertEquals(0, chamados.findAllByCliente_Usuario_EmailIgnoreCaseOrderByIdDesc("outra@example.com").size());
        try {
            mvc.perform(get("/cliente/chamados/" + chamado.getId())
                            .with(user("cliente@example.com").roles("CLIENTE")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view().name("cliente/chamado-detalhe"));
            mvc.perform(get("/cliente/chamados/" + chamado.getId())
                            .with(user("outra@example.com").roles("CLIENTE")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isNotFound());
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
        assertEquals(1, equipamentos.calcularDisponibilidade(equipamento.getId(), LocalDate.now().plusDays(5), LocalDate.now().plusDays(5)),
                "Manutenção em andamento continua bloqueando unidades após a data estimada.");
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> adminManutencao.cancelar(manutencao.getId()));
        adminManutencao.concluir(manutencao.getId());
        assertEquals(StatusManutencao.CONCLUIDA, manutencao.getStatus());
        assertEquals(LocalDate.now(), manutencao.getConcluidaEm());
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getInicio(), form.getPrevisaoFim()));
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), LocalDate.now().plusDays(5), LocalDate.now().plusDays(5)));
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
        assertEquals(1, equipamentos.calcularDisponibilidade(equipamento.getId(), form.getDataInicio(), form.getDataFim()), "A unidade continua ocupada enquanto a devolução aguarda confirmação.");
        mvc.perform(get("/cliente/contratos/" + contrato.getId()).with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isOk()).andExpect(view().name("cliente/contrato-detalhe"))
                .andExpect(content().string(containsString("DEVOLUCAO_SOLICITADA")));
        mvc.perform(get("/admin/devolucoes").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(view().name("admin/devolucoes"));
        mvc.perform(get("/admin/contratos/" + contrato.getId()).with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(view().name("admin/contrato-detalhe"))
                .andExpect(content().string(containsString("confirmar-devolucao")));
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
    void loginRealDirecionaCadaPerfilEAtualizaSessaoAposAlterarEmail() throws Exception {
        String senha = "senha-de-teste-segura-123";
        usuarios.save(new Usuario("Admin de teste", "admin-login@example.com", passwordEncoder.encode(senha), Perfil.ADMINISTRADOR));
        usuarios.save(new Usuario("Cliente de teste", "cliente-login@example.com", passwordEncoder.encode(senha), Perfil.CLIENTE));

        var loginAdmin = mvc.perform(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders
                        .formLogin("/login").user("username", "admin-login@example.com").password(senha))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/admin"))
                .andReturn();
        mvc.perform(get("/admin").session((org.springframework.mock.web.MockHttpSession) loginAdmin.getRequest().getSession(false)))
                .andExpect(status().isOk()).andExpect(view().name("admin/inicio"));

        var loginCliente = mvc.perform(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders
                        .formLogin("/login").user("username", "cliente-login@example.com").password(senha))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/cliente"))
                .andReturn();
        var sessaoCliente = (org.springframework.mock.web.MockHttpSession) loginCliente.getRequest().getSession(false);
        mvc.perform(get("/admin").session(sessaoCliente)).andExpect(status().isForbidden());
        mvc.perform(post("/cliente/perfil").session(sessaoCliente).with(csrf())
                        .param("nome", "Cliente atualizado")
                        .param("email", "cliente-atualizado@example.com")
                        .param("senhaAtual", "")
                        .param("novaSenha", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/cliente/perfil?salvo"));
        mvc.perform(get("/cliente").session(sessaoCliente))
                .andExpect(status().isOk()).andExpect(view().name("cliente/inicio"));
        assertEquals("cliente-atualizado@example.com", usuarios.findByEmailIgnoreCase("cliente-atualizado@example.com").orElseThrow().getEmail());
    }

    @Test
    void usuariosAutenticadosNaoRecebemTelaDeLoginOuCadastroEPublicoExibePainel() throws Exception {
        mvc.perform(get("/login").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/cliente"));
        mvc.perform(get("/cadastro").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/cliente"));
        mvc.perform(get("/catalogo").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Meu painel")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Acessar"))));
        mvc.perform(get("/catalogo").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Painel administrativo")));
    }
    @Test
    void administradorPodeRecusarOrcamentoPendenteELiberarReserva() throws Exception {
        var inicio = LocalDate.now().plusDays(2);
        var form = new SolicitacaoOrcamentoForm();
        form.setEquipamentoId(equipamento.getId());
        form.setEnderecoId(endereco.getId());
        form.setDataInicio(inicio);
        form.setDataFim(inicio.plusDays(1));
        form.setQuantidade(1);
        var orcamento = solicitacoes.solicitar("cliente@example.com", form);
        assertEquals(1, equipamentos.calcularDisponibilidade(equipamento.getId(), inicio, inicio.plusDays(1)));

        mvc.perform(get("/admin/orcamentos").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(view().name("admin/orcamentos"))
                .andExpect(content().string(containsString("Recusar orçamento")));

        mvc.perform(post("/admin/orcamentos/{id}/recusar", orcamento.getId())
                        .with(user("admin@example.com").roles("ADMINISTRADOR"))
                        .with(csrf()).param("motivo", "Período não disponível"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/admin/orcamentos?recusado"));

        entityManager.flush();
        entityManager.clear();
        assertEquals(com.wattron.model.StatusOrcamento.RECUSADO,
                orcamentos.findById(orcamento.getId()).orElseThrow().getStatus());
        assertEquals(2, equipamentos.calcularDisponibilidade(equipamento.getId(), inicio, inicio.plusDays(1)));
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
        mvc.perform(get("/admin/exportar/equipamentos").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/exportar/equipamentos").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Nome")));
        equipamentos.save(new Equipamento(equipamento.getCategoria(), "Compressor", "Demo", "CP-10",
                "Equipamento de teste", new BigDecimal("50.00"), 1));
        mvc.perform(get("/admin/catalogo").with(user("admin@example.com").roles("ADMINISTRADOR"))
                        .param("busca", "Escavadeira").param("categoriaId", equipamento.getCategoria().getId().toString()).param("ativo", "true"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Escavadeira")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Compressor"))));
        mvc.perform(get("/admin/exportar/equipamentos").with(user("admin@example.com").roles("ADMINISTRADOR"))
                        .param("busca", "Escavadeira").param("categoriaId", equipamento.getCategoria().getId().toString()).param("ativo", "true"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Escavadeira")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Compressor"))));
        mvc.perform(get("/admin").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("receita-chart")))
                .andExpect(content().string(containsString("estoque-chart")));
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

    @Test
    void documentosDeOrcamentoRespeitamPropriedadeDoCliente() throws Exception {
        var form=new SolicitacaoOrcamentoForm(); form.setEquipamentoId(equipamento.getId()); form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now()); form.setDataFim(LocalDate.now()); form.setQuantidade(1);
        var quote=solicitacoes.solicitar("cliente@example.com",form);
        mvc.perform(get("/orcamentos/"+quote.getId()+"/imprimir").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isOk()).andExpect(view().name("documento/orcamento"));
        mvc.perform(get("/orcamentos/"+quote.getId()+"/imprimir").with(user("outro@example.com").roles("CLIENTE")))
                .andExpect(status().isNotFound());
        var contrato=contratoService.aprovarOrcamento(quote.getId());
        pagamentoService.pagar("cliente@example.com",contrato.getId(),MetodoPagamento.PIX_SIMULADO);
        mvc.perform(get("/cliente/contratos/"+contrato.getId()+"/imprimir").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isOk()).andExpect(view().name("documento/contrato"));
        mvc.perform(get("/cliente/contratos/"+contrato.getId()+"/imprimir").with(user("outro@example.com").roles("CLIENTE")))
                .andExpect(status().isNotFound());
        mvc.perform(get("/cliente/contratos/"+contrato.getId()+"/comprovante").with(user("cliente@example.com").roles("CLIENTE")))
                .andExpect(status().isOk()).andExpect(view().name("documento/comprovante"));
        mvc.perform(get("/cliente/contratos/"+contrato.getId()+"/comprovante").with(user("outro@example.com").roles("CLIENTE")))
                .andExpect(status().isNotFound());
    }

    @Test
    void expiracaoDaReservaLiberaDisponibilidadeEAtualizaStatus() {
        var form=new SolicitacaoOrcamentoForm(); form.setEquipamentoId(equipamento.getId()); form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now().plusDays(2)); form.setDataFim(LocalDate.now().plusDays(2)); form.setQuantidade(1);
        var quote=solicitacoes.solicitar("cliente@example.com",form);
        assertEquals(1,equipamentos.calcularDisponibilidade(equipamento.getId(),form.getDataInicio(),form.getDataFim()));
        entityManager.flush();
        assertEquals(1,entityManager.createNativeQuery("update orcamentos set reserva_expira_em = :expira where id = :id")
                .setParameter("expira",java.time.LocalDateTime.now().minusMinutes(1)).setParameter("id",quote.getId()).executeUpdate());
        entityManager.clear();
        expiracaoReservas.expirar();
        entityManager.clear();
        assertEquals(com.wattron.model.StatusOrcamento.EXPIRADO,orcamentos.findById(quote.getId()).orElseThrow().getStatus());
        assertEquals(2,equipamentos.calcularDisponibilidade(equipamento.getId(),form.getDataInicio(),form.getDataFim()));
    }

    @Test
    void clienteCancelaOrcamentoPendenteELiberaReserva() throws Exception {
        var form=new SolicitacaoOrcamentoForm(); form.setEquipamentoId(equipamento.getId()); form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now().plusDays(3)); form.setDataFim(LocalDate.now().plusDays(3)); form.setQuantidade(1);
        var quote=solicitacoes.solicitar("cliente@example.com",form);
        assertEquals(1,equipamentos.calcularDisponibilidade(equipamento.getId(),form.getDataInicio(),form.getDataFim()));
        mvc.perform(post("/orcamentos/"+quote.getId()+"/cancelar").with(user("cliente@example.com").roles("CLIENTE")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertEquals(com.wattron.model.StatusOrcamento.CANCELADO,orcamentos.findById(quote.getId()).orElseThrow().getStatus());
        assertEquals(2,equipamentos.calcularDisponibilidade(equipamento.getId(),form.getDataInicio(),form.getDataFim()));
        mvc.perform(post("/orcamentos/"+quote.getId()+"/cancelar").with(user("cliente@example.com").roles("CLIENTE")).with(csrf()))
                .andExpect(status().isConflict());
        mvc.perform(post("/orcamentos/"+quote.getId()+"/cancelar").with(user("outro@example.com").roles("CLIENTE")).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void locacaoAtrasadaContinuaIndisponivelMesmoAposFimPrevisto() {
        var form=new SolicitacaoOrcamentoForm(); form.setEquipamentoId(equipamento.getId()); form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now()); form.setDataFim(LocalDate.now()); form.setQuantidade(1);
        var quote=solicitacoes.solicitar("cliente@example.com",form);
        var contrato=contratoService.aprovarOrcamento(quote.getId());
        pagamentoService.pagar("cliente@example.com",contrato.getId(),MetodoPagamento.PIX_SIMULADO);
        contratoService.iniciar(contrato.getId());
        org.springframework.test.util.ReflectionTestUtils.setField(contrato.getLocacoes().getFirst(),"dataFimPrevista",LocalDate.now().minusDays(1));
        contratoService.marcarAtrasada(contrato.getId(),contrato.getLocacoes().getFirst().getId());
        assertEquals(1,equipamentos.calcularDisponibilidade(equipamento.getId(),LocalDate.now(),LocalDate.now()));
    }

    @Test
    void indicadoresFinanceirosIgnoramEstornosEIncluemMesesSemReceita() throws Exception {
        var primeiroForm=new SolicitacaoOrcamentoForm(); primeiroForm.setEquipamentoId(equipamento.getId()); primeiroForm.setEnderecoId(endereco.getId());
        primeiroForm.setDataInicio(LocalDate.now().plusDays(1)); primeiroForm.setDataFim(LocalDate.now().plusDays(1)); primeiroForm.setQuantidade(1);
        var primeiroOrcamento=solicitacoes.solicitar("cliente@example.com",primeiroForm);
        var primeiroContrato=contratoService.aprovarOrcamento(primeiroOrcamento.getId());
        var primeiroPagamento=pagamentoService.pagar("cliente@example.com",primeiroContrato.getId(),MetodoPagamento.PIX_SIMULADO);
        org.junit.jupiter.api.Assertions.assertThrows(com.wattron.service.OrcamentoIndisponivelException.class,
                () -> pagamentoService.pagar("cliente@example.com",primeiroContrato.getId(),MetodoPagamento.PIX_SIMULADO));

        var segundoForm=new SolicitacaoOrcamentoForm(); segundoForm.setEquipamentoId(equipamento.getId()); segundoForm.setEnderecoId(endereco.getId());
        segundoForm.setDataInicio(LocalDate.now().plusDays(10)); segundoForm.setDataFim(LocalDate.now().plusDays(10)); segundoForm.setQuantidade(1);
        var segundoOrcamento=solicitacoes.solicitar("cliente@example.com",segundoForm);
        var segundoContrato=contratoService.aprovarOrcamento(segundoOrcamento.getId());
        pagamentoService.pagar("cliente@example.com",segundoContrato.getId(),MetodoPagamento.PIX_SIMULADO);
        contratoService.cancelar(segundoContrato.getId());
        var pendenteForm=new SolicitacaoOrcamentoForm(); pendenteForm.setEquipamentoId(equipamento.getId()); pendenteForm.setEnderecoId(endereco.getId());
        pendenteForm.setDataInicio(LocalDate.now().plusDays(20)); pendenteForm.setDataFim(LocalDate.now().plusDays(20)); pendenteForm.setQuantidade(1);
        solicitacoes.solicitar("cliente@example.com",pendenteForm);

        var receita=primeiroPagamento.getValor();
        assertEquals(receita,pagamentos.receitaConfirmada());
        assertEquals(receita,pagamentos.receitaEntre(LocalDate.now().withDayOfMonth(1).atStartOfDay(),LocalDate.now().withDayOfMonth(1).plusMonths(1).atStartOfDay()));
        var resultado=mvc.perform(get("/admin").with(user("admin@example.com").roles("ADMINISTRADOR")))
                .andExpect(status().isOk()).andReturn();
        var model=resultado.getModelAndView().getModel();
        assertEquals(receita,model.get("receitaTotal"));
        assertEquals(receita,model.get("receitaMes"));
        assertEquals(receita,model.get("ticketMedio"));
        assertEquals(1L,model.get("orcamentosPendentes"));
        assertEquals(0,model.get("equipamentosEmManutencao"));
        assertEquals(2,model.get("equipamentosDisponiveis"));
        assertEquals(0L,model.get("equipamentosAlugados"));
        assertEquals(0L,model.get("locacoesAtivas"));
        assertEquals(0L,model.get("devolucoesPendentes"));
        assertEquals(6,((java.util.List<?>)model.get("mesesReceita")).size());
        assertEquals(6,((java.util.List<?>)model.get("valoresReceita")).size());
        var receitaMensal=(java.util.List<?>)model.get("valoresReceita");
        assertEquals("0.00",receitaMensal.getFirst());
        assertEquals(receita.setScale(2,java.math.RoundingMode.HALF_UP).toPlainString(),receitaMensal.getLast());
        var estoque=(java.util.List<?>)model.get("estoqueValores");
        assertEquals(4,estoque.size());
        assertEquals(2,((Number)estoque.get(0)).intValue());
        assertEquals(0,((Number)estoque.get(1)).intValue());
        assertEquals(0,((Number)estoque.get(2)).intValue());
        assertEquals(0,((Number)estoque.get(3)).intValue());
        mvc.perform(get("/admin/contratos").with(user("admin@example.com").roles("ADMINISTRADOR")).param("status","AGENDADO"))
                .andExpect(status().isOk()).andExpect(view().name("admin/contratos"))
                .andExpect(content().string(containsString(primeiroContrato.getNumero())))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString(segundoContrato.getNumero()))));
        mvc.perform(get("/admin/exportar/contratos").with(user("admin@example.com").roles("ADMINISTRADOR")).param("status","AGENDADO"))
                .andExpect(status().isOk()).andExpect(content().string(containsString(primeiroContrato.getNumero())))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString(segundoContrato.getNumero()))));
        mvc.perform(get("/admin/exportar/locacoes").with(user("admin@example.com").roles("ADMINISTRADOR")).param("statusLocacao","AGENDADA"))
                .andExpect(status().isOk()).andExpect(content().string(containsString(primeiroContrato.getNumero())))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString(segundoContrato.getNumero()))));
    }

    @Test
    void clienteNaoPodeEditarEnderecoDeOutroCliente() throws Exception {
        var owner=usuarios.save(new Usuario("Outro Cliente","outro-cliente@example.com","hash",Perfil.CLIENTE));
        clientes.save(new Cliente(owner,null,null));
        mvc.perform(post("/cliente/enderecos/"+endereco.getId()).with(user("outro-cliente@example.com").roles("CLIENTE")).with(csrf())
                .param("apelido","Casa").param("cep","01001-000").param("logradouro","Rua B").param("numero","2")
                .param("bairro","Centro").param("cidade","São Paulo").param("estado","SP"))
                .andExpect(status().isNotFound());
    }

    @Test
    void confirmacaoDeDevolucaoComDanoCriaManutencaoEImpedeDuplicidade() throws Exception {
        var form=new SolicitacaoOrcamentoForm(); form.setEquipamentoId(equipamento.getId()); form.setEnderecoId(endereco.getId());
        form.setDataInicio(LocalDate.now()); form.setDataFim(LocalDate.now()); form.setQuantidade(1);
        var quote=solicitacoes.solicitar("cliente@example.com",form); var contrato=contratoService.aprovarOrcamento(quote.getId());
        pagamentoService.pagar("cliente@example.com",contrato.getId(),MetodoPagamento.PIX_SIMULADO); contratoService.iniciar(contrato.getId());
        org.junit.jupiter.api.Assertions.assertEquals(contrato.getOrcamento().getTotal(),pagamentos.receitaConfirmada());
        var locacaoId=contrato.getLocacoes().getFirst().getId(); contratoService.solicitarDevolucao("cliente@example.com",contrato.getId(),locacaoId);
        org.junit.jupiter.api.Assertions.assertThrows(com.wattron.service.OrcamentoIndisponivelException.class,
                () -> contratoService.solicitarDevolucao("cliente@example.com",contrato.getId(),locacaoId));
        mvc.perform(post("/admin/contratos/"+contrato.getId()+"/locacoes/"+locacaoId+"/confirmar-devolucao")
                .with(user("admin@example.com").roles("ADMINISTRADOR")).with(csrf()).param("condicao","DANIFICADA")
                .param("observacoes","Inspeção necessária").param("manutencao","false").param("dataDevolucao",LocalDate.now().toString()))
                .andExpect(status().is3xxRedirection());
        var ended=contratos.findById(contrato.getId()).orElseThrow();
        assertEquals(StatusLocacao.ENCERRADA,ended.getLocacoes().getFirst().getStatus());
        assertEquals("DANIFICADA",ended.getLocacoes().getFirst().getCondicaoDevolucao());
        assertEquals("Inspeção necessária",ended.getLocacoes().getFirst().getObservacoesDevolucao());
        assertEquals(1,manutencoes.findAllByOrderByInicioDescIdDesc().stream().filter(m->m.getEquipamento().getId().equals(equipamento.getId())).count());
        org.junit.jupiter.api.Assertions.assertEquals(contrato.getOrcamento().getTotal(),pagamentos.receitaConfirmada(),"Pagamento confirmado permanece na receita após a devolução.");
        org.junit.jupiter.api.Assertions.assertThrows(com.wattron.service.OrcamentoIndisponivelException.class,
                ()->contratoService.devolver(contrato.getId(),locacaoId,LocalDate.now(),"APTA",null,false));
        assertEquals(1,equipamentos.calcularDisponibilidade(equipamento.getId(),LocalDate.now(),LocalDate.now()));
    }
}
