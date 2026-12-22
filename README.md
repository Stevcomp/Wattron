# Wattron

Plataforma acadêmica para locação e gerenciamento de equipamentos industriais. Clientes consultam o catálogo, solicitam orçamentos e acompanham contratos, pagamentos e devoluções. A equipe administrativa organiza equipamentos, disponibilidade, manutenção e atendimento.

## Tecnologias e arquitetura

- Java 21 e Spring Boot 4.2.0
- Spring MVC, Spring Security, Spring Data JPA e Hibernate
- Thymeleaf, HTML, CSS e JavaScript
- MySQL ou MariaDB compatível
- Maven Wrapper, JUnit e H2 nos testes

A aplicação é um monólito organizado por responsabilidades. Uma ação percorre a tela Thymeleaf, o controller, um serviço transacional, o repository JPA e o banco de dados. O PHP não é necessário para executar a aplicação.

## Requisitos

- JDK 21
- MySQL 8 ou MariaDB compatível em uma instância local
- Maven Wrapper incluído no repositório

## Banco de dados

1. Inicie um servidor MySQL ou MariaDB.
2. Importe `Wattron.sql` em uma instalação nova usando MySQL Workbench, phpMyAdmin ou o cliente SQL. O script cria e seleciona o banco `wattron`, as tabelas e os equipamentos/categorias demonstrativos. Ele não apaga tabelas ou registros existentes.
3. Crie um usuário de aplicação com acesso ao banco `wattron` e configure as variáveis abaixo.

O Hibernate usa `spring.jpa.hibernate.ddl-auto=validate`: o esquema existente é validado na inicialização e não é criado ou alterado automaticamente. Dados de clientes e administração não são inseridos pelo SQL.

Para atualizar uma instalação existente sem apagar registros, execute `catalogo-incremental.sql` no banco `wattron`. O script é idempotente, preserva os produtos existentes e adiciona os novos equipamentos e categorias demonstrativos. As fotografias disponíveis ficam em `src/main/resources/static/images/equipamentos/`; produtos sem fotografia cadastrada exibem o fallback visual.

Exemplo para importar pelo cliente MySQL, após confirmar que a instância de destino é a instalação de desenvolvimento:

```shell
mysql -u root -p < Wattron.sql
```

## Variáveis de ambiente

Copie `.env.example` para um arquivo local ou defina as variáveis no sistema operacional. O Spring Boot não carrega automaticamente um arquivo `.env`; no Windows, configure-as na sessão antes de iniciar a aplicação.

| Variável | Uso | Padrão |
| --- | --- | --- |
| `WATTRON_DB_URL` | URL JDBC do banco | `jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo` |
| `WATTRON_DB_USER` | Usuário do banco | `wattron_app` |
| `WATTRON_DB_PASSWORD` | Senha do banco | vazio |
| `WATTRON_FREIGHT_PER_KM` | Tarifa de entrega por quilômetro, em reais | `6.75` |
| `WATTRON_BOOTSTRAP_ADMIN_NAME` | Nome para criação inicial do administrador | vazio |
| `WATTRON_BOOTSTRAP_ADMIN_EMAIL` | E-mail para criação inicial do administrador | vazio |
| `WATTRON_BOOTSTRAP_ADMIN_PASSWORD` | Senha forte para criação inicial do administrador | vazio |

Retirada presencial tem frete zero. Na entrega, a distância informada é uma estimativa e o serviço usa a tarifa configurada; a tarifa e os valores calculados ficam registrados no orçamento para preservar o histórico. A tarifa deve ser um valor positivo com até duas casas decimais.

## Primeiro administrador e cadastro de cliente

Para criar o primeiro administrador, configure em conjunto `WATTRON_BOOTSTRAP_ADMIN_NAME`, `WATTRON_BOOTSTRAP_ADMIN_EMAIL` e `WATTRON_BOOTSTRAP_ADMIN_PASSWORD` antes da primeira inicialização. Use senha forte com pelo menos 16 caracteres. O bootstrap é criado uma única vez e a senha é armazenada com BCrypt. Depois, remova as três variáveis da sessão de execução. O projeto não inclui senha administrativa fixa.

Após a autenticação, contas com perfil `ADMINISTRADOR` seguem para `/admin`; contas `CLIENTE` seguem para `/cliente`. O cadastro público sempre cria clientes e não oferece promoção de perfil.

Clientes podem criar sua própria conta em `/cadastro` e entrar em `/login`. A aplicação exige um endereço cadastrado para solicitar um orçamento.

## Executar

Windows PowerShell:

```powershell
$env:WATTRON_DB_URL = 'jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo'
$env:WATTRON_DB_USER = 'wattron_app'
$env:WATTRON_DB_PASSWORD = 'sua-senha-local'
.\mvnw.cmd spring-boot:run
```

Linux ou macOS:

```shell
export WATTRON_DB_URL='jdbc:mysql://localhost:3306/wattron?useSSL=false&serverTimezone=America/Sao_Paulo'
export WATTRON_DB_USER='wattron_app'
export WATTRON_DB_PASSWORD='sua-senha-local'
./mvnw spring-boot:run
```

Abra `http://localhost:8080`. Não registre senhas no Git nem em arquivos compartilhados.

## Testes e empacotamento

Os testes usam JUnit e H2 e não requerem um servidor MySQL. Execute:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

Linux ou macOS: `./mvnw clean test` e `./mvnw clean package`. A compatibilidade do SQL com uma instância MySQL/MariaDB deve ser validada separadamente; H2 não substitui esse teste.

## Demonstração estática e Vercel

Abra `docs/index.html` diretamente ou publique a pasta `docs/` como site estático. Na Vercel, mantenha a raiz do repositório como diretório do projeto: `vercel.json` limita o diretório de saída a `docs`, que contém somente a demonstração pública. A demo usa dados fictícios e `localStorage`, não acessa o Java ou o banco e não implementa autenticação real. O botão “Restaurar dados de exemplo” limpa as interações locais.

## Estrutura principal

```text
src/main/java/com/wattron/       aplicação, controllers e serviços
src/main/resources/templates/    páginas Thymeleaf
src/main/resources/static/       CSS e imagens da aplicação
src/test/java/                   testes automatizados
docs/                            demonstração estática independente
Wattron.sql                      esquema e carga inicial demonstrativa
```

## Escopo acadêmico e créditos

Este projeto nasceu como trabalho acadêmico desenvolvido em equipe. A migração para Java/Spring Boot preserva o histórico Git original e os créditos dos participantes registrados no projeto. O repositório atual não depende de PHP nem Apache. Pagamentos e a entrega são demonstrativos; o produto não integra meios de pagamento ou serviços externos de roteirização.
