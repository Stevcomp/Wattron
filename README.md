# Wattron

Plataforma acadêmica de locação de equipamentos industriais. Clientes consultam catálogo, solicitam orçamentos e acompanham contratos; administradores gerenciam catálogo, solicitações, manutenção e suporte.

## Stack e arquitetura

Java 21, Spring Boot 4.2.0, Spring MVC, Spring Security, Spring Data JPA/Hibernate, Thymeleaf, MySQL, Maven Wrapper e H2 nos testes. O fluxo é navegador → controller → service transacional → repository JPA → banco → template.

## Requisitos e execução

Requer JDK 21 e MySQL ou MariaDB compatível. Importe `Wattron.sql` apenas em uma instância/banco de instalação novo; o script usa `CREATE DATABASE IF NOT EXISTS` e não apaga dados existentes. Configure `WATTRON_DB_URL`, `WATTRON_DB_USER` e `WATTRON_DB_PASSWORD` no ambiente. Hibernate usa `ddl-auto=validate`.

Windows:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

Linux/macOS: `./mvnw clean test`, `./mvnw clean package` e `./mvnw spring-boot:run`. A aplicação local fica em `http://localhost:8080`.

## Administrador inicial e cliente

No primeiro início, configure temporariamente `WATTRON_BOOTSTRAP_ADMIN_NAME`, `WATTRON_BOOTSTRAP_ADMIN_EMAIL` e `WATTRON_BOOTSTRAP_ADMIN_PASSWORD`; use senha forte com ao menos 16 caracteres. A senha é armazenada com BCrypt. Remova as variáveis após o bootstrap. Não há credenciais padrão. Clientes se cadastram em `/cadastro` e entram em `/login`.

## Orçamentos e frete

Retirada presencial não cobra frete. Entrega usa a tarifa de R$ 6,75/km e uma distância estimada informada no pedido; a equipe confirma a cotação. Os valores e preços ficam congelados no orçamento. Pagamentos são apenas demonstrativos.

## Demonstração estática

Abra `docs/index.html` ou configure Vercel para publicar a pasta `docs/`; `vercel.json` encaminha as rotas para a demonstração sem expor a aplicação Java. A demo usa exclusivamente dados fictícios e não requer backend.

## Estrutura

- `src/main/java/com/wattron`: controllers, DTOs, configuração, entidades, repositories e services.
- `src/main/resources/templates`: páginas Thymeleaf.
- `src/main/resources/static`: CSS e recursos da aplicação.
- `src/test`: testes JUnit com H2.
- `docs`: relatório técnico e demonstração estática.
- `Wattron.sql`: esquema e amostra para instalação.

## Limitações acadêmicas e histórico

Pagamentos e frete são demonstrativos; a distância de entrega exige confirmação operacional. Os arquivos PHP acadêmicos permanecem no histórico/árvore legada para preservar créditos e comparação histórica, e não são necessários para executar o Spring Boot. A validação automatizada atual usa H2; valide o SQL e o mapeamento contra MySQL/MariaDB isolado antes de uso real.

Projeto acadêmico desenvolvido em equipe; os créditos originais são preservados no histórico Git.
