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

A demonstração não se conecta à aplicação Java nem ao MySQL. Ela não oferece autenticação real, processamento de pagamentos ou persistência compartilhada entre usuários. A aplicação completa é executada localmente com Spring Boot e banco MySQL/MariaDB. A configuração em [`vercel.json`](vercel.json) define `docs/` como diretório de saída; depois da publicação, substitua o link relativo no cabeçalho pela URL pública da Vercel.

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

- Dashboard personalizado com visão de orçamentos, contratos e locações.
- Gerenciamento de perfil e endereços de entrega ou retirada.
- Solicitação, consulta e cancelamento de orçamentos pendentes.
- Cálculo de diárias e frete estimado durante a solicitação.
- Acompanhamento de contratos, pagamentos simulados e histórico das locações vinculadas.
- Solicitação de devolução de equipamentos.
- Impressão de orçamento, contrato e comprovante demonstrativo.
- Atendimento e suporte por chamados com histórico de mensagens.

### Área administrativa

- Dashboard com indicadores operacionais e financeiros, incluindo gráficos de receita e estoque.
- Cadastro, edição e ativação de categorias e equipamentos.
- Gestão de clientes e situação de contas e perfis.
- Controle de estoque e disponibilidade por período.
- Análise e gerenciamento de orçamentos.
- Gerenciamento de contratos e locações.
- Acompanhamento financeiro dos pagamentos demonstrativos.
- Devoluções, atrasos e condição dos equipamentos recebidos.
- Registro e acompanhamento de manutenções.
- Atendimento de chamados e exportação de relatórios em CSV.

## Tecnologias utilizadas

| Camada | Tecnologia | Finalidade |
| --- | --- | --- |
| Linguagem | Java 21 | Implementar a aplicação e as regras de negócio. |
| Framework | Spring Boot 4.2.0 | Configurar e executar o servidor da aplicação. |
| Web | Spring MVC | Mapear requisições HTTP para controllers e respostas. |
| Segurança | Spring Security | Autenticar usuários e restringir rotas por perfil. |
| Persistência | Spring Data JPA e Hibernate | Mapear entidades e acessar o banco relacional. |
| Templates | Thymeleaf | Renderizar páginas HTML no servidor. |
| Interface | HTML5, CSS3 e JavaScript | Construir páginas responsivas e interações do navegador. |
| Banco de dados | MySQL 8 ou MariaDB compatível | Persistir contas, catálogo, orçamentos e operações. |
| Build | Maven Wrapper | Padronizar a execução do Maven sem exigir instalação global. |
| Testes | JUnit, Spring Boot Test, Spring Security Test e H2 | Exercitar regras de negócio, integração MVC e autorização. |
| Repositório e hospedagem estática | Git, GitHub e Vercel | Versionar o projeto e publicar a demonstração independente da pasta `docs/`. |

## Arquitetura do sistema

A aplicação principal é um monólito Spring MVC com renderização no servidor. Uma requisição passa pelo controller, que valida a entrada e chama o serviço responsável; os serviços concentram regras e transações, e os repositórios acessam o banco por JPA. O controller então prepara o modelo usado por um template Thymeleaf.

```mermaid
flowchart LR
    B[Navegador] --> C[Controllers MVC]
    C --> D[DTOs e validação]
    C --> S[Services e regras de negócio]
    S --> R[Repositories JPA]
    R --> H[Hibernate]
    H --> DB[(MySQL / MariaDB)]
    C --> T[Templates Thymeleaf]
    T --> B
```

| Camada | Responsabilidade |
| --- | --- |
| `controller` | Atender rotas, coordenar formulários e preparar modelos de tela. |
| `service` | Aplicar regras de negócio e coordenar operações transacionais. |
| `repository` | Consultar e persistir entidades com Spring Data JPA. |
| `model` | Representar entidades e estados do domínio, como orçamento, contrato, locação e manutenção. |
| `dto` | Transportar e validar dados recebidos dos formulários. |
| `config` | Definir a cadeia de segurança e o codificador BCrypt. |
| `templates` | Renderizar páginas públicas, de cliente e administrativas com Thymeleaf. |
| `static` | Fornecer estilos CSS, JavaScript, ícones e imagens. |

## Diferenciais técnicos

- **Acesso por perfil:** Spring Security limita as rotas administrativas a `ADMINISTRADOR` e as rotas privadas do cliente a `CLIENTE`.
- **Senhas e CSRF:** senhas são codificadas com BCrypt; a proteção CSRF padrão do Spring Security permanece ativa nos formulários mutáveis.
- **Validação no servidor:** DTOs com Bean Validation e verificações de propriedade impedem que o usuário opere endereços, orçamentos ou contratos de outra conta.
- **Reserva transacional de estoque:** a solicitação de orçamento usa transação e bloqueio pessimista do equipamento antes de conferir a disponibilidade e reservar unidades.
- **Disponibilidade por período:** consultas consideram reservas válidas, locações ativas e unidades em manutenção nas datas pedidas.
- **Expiração de reservas:** orçamentos pendentes reservam estoque por 30 minutos; um serviço agendado expira reservas vencidas.
- **Frete configurável:** a tarifa por quilômetro vem da variável `WATTRON_FREIGHT_PER_KM`; frete e tarifa usados ficam registrados no orçamento.
- **Devolução ligada à manutenção:** a equipe registra condição e observações da devolução e pode encaminhar o equipamento para manutenção.
- **Relatórios CSV:** a área administrativa exporta dados de equipamentos, clientes, contratos, pagamentos, locações e indicadores financeiros.
- **Testes automatizados:** a suíte inclui testes unitários e integração MVC com H2, cobrindo regras de negócio e acesso por perfil.

O banco usa `ddl-auto=validate` para conferir o esquema na inicialização, evitando alterações automáticas de tabelas. H2 é usado apenas nos testes; compatibilidade final com MySQL/MariaDB precisa de validação nesse banco.

## Evolução do projeto

A Wattron começou como uma aplicação acadêmica em PHP, com páginas e responsabilidades distribuídas entre as áreas pública, cliente e administrativa. A versão atual migra a aplicação para Java 21 e Spring Boot, organiza o código em camadas e concentra regras reutilizáveis em serviços transacionais. Essa estrutura facilita a manutenção, o controle de acesso e a cobertura automatizada. O histórico do repositório mantém a evolução e os créditos do trabalho em equipe.

## Executar localmente

### Requisitos

- JDK 21.
- MySQL 8 ou MariaDB compatível em execução.
- Maven Wrapper incluído no repositório (`mvnw.cmd` no Windows e `mvnw` em Linux/macOS).

### 1. Obter o código e conferir o Java

```bash
git clone https://github.com/Stevcomp/Wattron.git
cd Wattron
java -version
```

Instale e configure o JDK 21 se `java -version` não indicar essa versão. O Maven Wrapper usa o Java disponível no ambiente.

### 2. Preparar o banco

Inicie o MySQL/MariaDB e importe [`Wattron.sql`](Wattron.sql) em uma instalação nova. O script de instalação cria o banco `wattron`, as tabelas relacionais e categorias e equipamentos demonstrativos. Ele não apaga tabelas ou registros existentes. Por exemplo, com o cliente MySQL:

```bash
mysql -u root -p < Wattron.sql
```

Crie então um usuário de aplicação com acesso ao banco `wattron`. Para uma base já instalada, [`catalogo-incremental.sql`](catalogo-incremental.sql) atualiza somente os dados demonstrativos de categorias e equipamentos; não substitui o esquema de `Wattron.sql` nem apaga produtos existentes.

O Hibernate está configurado com `ddl-auto=validate`: a aplicação valida o esquema, mas não cria nem altera tabelas automaticamente. Cadastros de clientes e administradores não são inseridos pela carga SQL.

### 3. Configurar variáveis de ambiente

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

### 4. Criar o primeiro administrador (opcional)

Para habilitar a criação inicial do administrador, defina juntas as três variáveis `WATTRON_BOOTSTRAP_ADMIN_*` antes da primeira inicialização. A senha precisa ter pelo menos 16 caracteres; ela é armazenada com BCrypt. O bootstrap cria uma conta apenas quando ainda não existe administrador ativo. Depois de iniciar, remova as três variáveis do ambiente. O projeto não fornece uma senha administrativa fixa.

O cadastro público em `/cadastro` cria contas de cliente, que podem entrar em `/login`. Após autenticar, clientes são direcionados à área `/cliente` e administradores à área `/admin`.

### 5. Iniciar a aplicação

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

Em Linux ou macOS, use `./mvnw clean test` e `./mvnw clean package`. A suíte cobre cálculo e solicitação de orçamento, disponibilidade e reserva, cadastro, perfil, contratos, pagamentos simulados, devolução, manutenção, exportação CSV, bootstrap administrativo e autorização de rotas. Na última execução de `clean test`, foram aprovados **52 testes**, com **0 falhas, 0 erros e 0 ignorados**. Os relatórios do Surefire ficam em `target/surefire-reports/`; o JAR executável gerado por `package` fica em `target/wattron-1.0.0-SNAPSHOT.jar`.

Os testes de integração usam H2 em memória no modo MySQL; não validam completamente dialeto, esquema nem bloqueios concorrentes em MySQL/MariaDB real. A compatibilidade com MariaDB deve ser verificada separadamente nesse banco.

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

Projeto acadêmico desenvolvido em equipe. A evolução para Java e Spring Boot mantém o histórico Git e os créditos dos participantes registrados no repositório. O histórico identifica contribuições de [Miguel Cantarino](https://github.com/miglizz08) e [Felipe Stevanato](https://github.com/Stevcomp), entre outros colaboradores.

Os README e relatórios históricos consultados não trazem a instituição de ensino nem uma relação formal completa dos integrantes. Esses dados não foram presumidos; podem ser acrescentados quando confirmados pela equipe.
