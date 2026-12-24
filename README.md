<div align="center">
  <img src="src/main/resources/static/images/wattron-logo.png" alt="Wattron" width="260">
  <h1>WATTRON</h1>
  <p>Locação e gestão de equipamentos industriais em uma plataforma web.</p>

  <p>
    <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" alt="Java 21">
    <img src="https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 4.2.0">
    <img src="https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white" alt="MySQL 8">
    <img src="https://img.shields.io/badge/Thymeleaf-templates-005F0F?logo=thymeleaf&logoColor=white" alt="Thymeleaf">
    <img src="https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white" alt="Maven Wrapper">
  </p>

  <p><strong><a href="docs/index.html">▶ Explorar demonstração interativa</a></strong></p>
  <!-- Após publicar na Vercel, substitua o link relativo acima e este comentário pela URL pública da demonstração. -->
</div>

## Sobre o projeto

A Wattron é uma plataforma para aproximar empresas de equipamentos industriais e os clientes que precisam alugá-los. Ela organiza em um só lugar a consulta ao catálogo, a solicitação de orçamentos e o acompanhamento de contratos, pagamentos demonstrativos, locações e devoluções. Para a equipe, reúne ferramentas de operação para catálogo, estoque, manutenção, atendimento e relatórios.

O fluxo começa com a consulta de equipamentos e disponibilidade para um período. Um cliente cadastrado escolhe o item, a quantidade, as datas e o endereço; o sistema calcula as diárias e, quando há entrega, uma estimativa de frete. A equipe analisa o orçamento e pode convertê-lo em contrato. O cliente acompanha a locação e solicita a devolução, que pode ser confirmada pela administração com registro da condição do equipamento e eventual encaminhamento para manutenção.

O projeto nasceu como trabalho acadêmico desenvolvido em equipe e evoluiu de uma versão anterior para um monólito Java com Spring Boot. A migração preserva o histórico Git e os créditos dos participantes. A aplicação atual não depende de PHP ou Apache.

## Demonstração interativa

A pasta [`docs/`](docs/) contém uma demonstração estática independente, feita para explorar os principais conceitos da Wattron diretamente no navegador. Ela apresenta catálogo com busca, filtros e ordenação, consulta demonstrativa de disponibilidade, simulação de orçamento e visões de cliente e administração. As interações e os registros de exemplo ficam no `localStorage` do navegador.

A demonstração não se conecta à aplicação Java nem ao MySQL. Ela não oferece autenticação real, processamento de pagamentos ou persistência compartilhada entre usuários. A aplicação completa é executada localmente com Spring Boot e banco MySQL/MariaDB.

## Prévia do sistema

<!-- Capturar a página inicial da aplicação Spring Boot em execução, com navegação e chamada principal visíveis. Salvar como docs/screenshots/pagina-inicial.png. -->

<!-- Capturar o catálogo real com busca, filtros, ordenação e cartões de equipamentos visíveis. Salvar como docs/screenshots/catalogo-equipamentos.png. -->

<!-- Capturar a página de detalhes de um equipamento, mostrando descrição, valor da diária e disponibilidade. Salvar como docs/screenshots/detalhes-equipamento.png. -->

<!-- Capturar o formulário real de solicitação de orçamento, com equipamento, período, quantidade e opção de retirada/entrega. Usar dados fictícios. Salvar como docs/screenshots/solicitacao-orcamento.png. -->

<!-- Capturar o dashboard autenticado de cliente com indicadores, orçamentos ou contratos de demonstração. Usar conta e dados fictícios. Salvar como docs/screenshots/dashboard-cliente.png. -->

<!-- Capturar o dashboard administrativo com indicadores operacionais e navegação de gestão. Usar dados fictícios. Salvar como docs/screenshots/dashboard-administrativo.png. -->

<!-- Capturar a tela administrativa de equipamentos e locações, mostrando listagem e status. Usar dados fictícios. Salvar como docs/screenshots/gestao-equipamentos-locacoes.png. -->

## Funcionalidades

### Área pública

- Apresentação institucional e páginas de contato e informações.
- Catálogo com pesquisa por texto, filtros, ordenação e paginação.
- Consulta de disponibilidade por período e detalhes dos equipamentos.
- Cadastro público de clientes e autenticação.

### Área do cliente

- Dashboard com visão de orçamentos, contratos e locações.
- Cadastro e manutenção de endereços e dados de perfil.
- Solicitação, consulta e cancelamento de orçamentos pendentes.
- Acompanhamento de contratos, pagamentos demonstrativos e locações.
- Solicitação de devolução, consulta de chamados e troca de mensagens com a equipe.
- Impressão de orçamento, contrato e comprovante demonstrativo.

### Área administrativa

- Dashboard com indicadores de catálogo, estoque, receita, contratos, locações, devoluções, manutenção e chamados.
- Cadastro, edição e ativação de categorias e equipamentos.
- Análise de orçamentos e gestão de contratos e locações.
- Acompanhamento de devoluções, atrasos e condição dos equipamentos devolvidos.
- Registro e acompanhamento de manutenções.
- Gestão de usuários, situação das contas e perfis.
- Atendimento de chamados e exportação de relatórios em CSV.

## Tecnologias e competências

| Camada | Tecnologias e práticas |
| --- | --- |
| Linguagem e plataforma | Java 21 |
| Aplicação web | Spring Boot 4.2.0, Spring MVC e Thymeleaf |
| Persistência | Spring Data JPA, Hibernate e MySQL/MariaDB |
| Segurança e validação | Spring Security, BCrypt, Bean Validation, controle de acesso por perfil e verificação de propriedade dos registros |
| Interface | HTML semântico, CSS responsivo e JavaScript |
| Testes | JUnit, Spring Boot Test, Spring Security Test e H2 |
| Build | Maven Wrapper |

A arquitetura é um monólito dividido em controllers, serviços, repositórios, modelos e DTOs. Os controllers conectam as rotas e formulários aos serviços; regras de negócio e operações transacionais ficam nos serviços; Spring Data JPA e Hibernate fazem o acesso ao banco. As páginas do sistema são renderizadas no servidor com Thymeleaf.

## Executar localmente

### Requisitos

- JDK 21.
- MySQL 8 ou MariaDB compatível em execução.
- Maven Wrapper incluído no repositório (`mvnw.cmd` no Windows e `mvnw` em Linux/macOS).

### 1. Preparar o banco

Inicie o MySQL/MariaDB e importe [`Wattron.sql`](Wattron.sql) em uma instalação nova. O script cria o banco `wattron`, as tabelas relacionais e categorias e equipamentos demonstrativos. Ele não apaga tabelas ou registros existentes.

Crie um usuário de aplicação com acesso ao banco `wattron`. Para atualizar uma instalação existente com os dados incrementais de catálogo, use [`catalogo-incremental.sql`](catalogo-incremental.sql); o script é idempotente e preserva os produtos existentes.

O Hibernate está configurado com `ddl-auto=validate`: a aplicação valida o esquema, mas não cria nem altera tabelas automaticamente. Cadastros de clientes e administradores não são inseridos pela carga SQL.

### 2. Configurar variáveis de ambiente

O arquivo [`.env.example`](.env.example) serve como referência. O Spring Boot não carrega `.env` automaticamente; defina as variáveis no ambiente do processo que inicia a aplicação.

| Variável | Finalidade | Valor padrão |
| --- | --- | --- |
| `WATTRON_DB_URL` | URL JDBC do banco | `jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo` |
| `WATTRON_DB_USER` | Usuário do banco | `wattron_app` |
| `WATTRON_DB_PASSWORD` | Senha do usuário | vazio |
| `WATTRON_FREIGHT_PER_KM` | Tarifa estimada de entrega por km | `6.75` |
| `WATTRON_BOOTSTRAP_ADMIN_NAME` | Nome do administrador inicial | vazio |
| `WATTRON_BOOTSTRAP_ADMIN_EMAIL` | E-mail do administrador inicial | vazio |
| `WATTRON_BOOTSTRAP_ADMIN_PASSWORD` | Senha do administrador inicial | vazio |

Exemplo no PowerShell:

```powershell
$env:WATTRON_DB_URL = 'jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo'
$env:WATTRON_DB_USER = 'wattron_app'
$env:WATTRON_DB_PASSWORD = 'sua-senha-local'
```

### 3. Criar o primeiro administrador (opcional)

Para habilitar a criação inicial do administrador, defina juntas as três variáveis `WATTRON_BOOTSTRAP_ADMIN_*` antes da primeira inicialização. A senha precisa ter pelo menos 16 caracteres; ela é armazenada com BCrypt. O bootstrap cria uma conta apenas quando ainda não existe administrador ativo. Depois de iniciar, remova as três variáveis do ambiente. O projeto não fornece uma senha administrativa fixa.

O cadastro público cria contas de cliente. Após autenticar, clientes são direcionados à área `/cliente` e administradores à área `/admin`.

### 4. Iniciar a aplicação

No Windows, o script [`iniciar.ps1`](iniciar.ps1) verifica a conexão com o MySQL e a disponibilidade da porta antes de executar o Maven:

```powershell
.\iniciar.ps1
```

Para escolher outra porta:

```powershell
.\iniciar.ps1 -Port 8081
```

Alternativamente, execute diretamente o Spring Boot:

```powershell
.\mvnw.cmd spring-boot:run
```

Em Linux ou macOS:

```bash
export WATTRON_DB_URL='jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo'
export WATTRON_DB_USER='wattron_app'
export WATTRON_DB_PASSWORD='sua-senha-local'
./mvnw spring-boot:run
```

Abra `http://localhost:8080` (ou a porta escolhida). Não registre senhas no Git nem em arquivos compartilhados.

## Testes e empacotamento

Os testes automatizados usam JUnit e banco H2 em modo compatível com MySQL; não precisam de um servidor MySQL. Para executá-los:

```powershell
.\mvnw.cmd clean test
```

Para gerar o pacote executável:

```powershell
.\mvnw.cmd clean package
```

Em Linux ou macOS, use `./mvnw clean test` e `./mvnw clean package`. A suíte cobre regras de orçamento, cadastro, perfil, contratos, exportação CSV, bootstrap administrativo e integração de orçamento. Os testes com H2 não substituem uma validação de compatibilidade do SQL em MySQL/MariaDB.

## Estrutura do repositório

```text
src/main/java/com/wattron/        aplicação, controllers, serviços, modelos e repositórios
src/main/resources/templates/     páginas e fragments Thymeleaf
src/main/resources/static/        CSS, JavaScript, ícones e imagens
src/test/java/                    testes automatizados
src/test/resources/               configuração de testes com H2
docs/                             demonstração estática independente
Wattron.sql                       esquema e carga inicial demonstrativa
catalogo-incremental.sql          atualização incremental do catálogo
```

## Escopo demonstrativo

O pagamento e a entrega são demonstrativos. A aplicação não integra um provedor financeiro, serviço de roteirização ou cálculo de distância externo. O valor de entrega é estimado com base na distância informada e na tarifa configurada; retirada presencial não cobra frete. A tarifa e os valores calculados são registrados no orçamento para manter o histórico.

## Créditos

Projeto acadêmico desenvolvido em equipe. A evolução para Java e Spring Boot mantém o histórico Git e os créditos dos participantes registrados no repositório.
