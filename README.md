# Wattron

Projeto acadêmico desenvolvido em equipe para apoiar uma empresa de equipamentos de mecatrônica industrial. O produto conecta clientes e equipe administrativa em jornadas de catálogo, orçamentos, contratos e suporte. Os créditos e a implementação original em PHP foram preservados nas pastas `ADMINISTRADOR/`, `CLIENTE/`, `GLOBAIS/` e `PARTES/` enquanto a migração incremental para Java avança.

## Estado da migração

A aplicação Java usa Java 21, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, Spring Security e MySQL. A estrutura atual tem cadastro e autenticação por sessão, catálogo público, endereços privados, solicitação e acompanhamento de orçamento, aprovação administrativa, contrato/locação, pagamento demonstrativo e suporte com chamados e respostas associadas ao cliente e ao autor. O esquema de referência e dados demonstrativos ficam em `Wattron.sql`; o Hibernate valida o esquema existente em vez de alterá-lo automaticamente.

Fluxos disponíveis: navegador → controladores MVC → serviços → repositórios JPA → banco → modelos Thymeleaf. Orçamentos pendentes reservam estoque por 30 minutos e armazenam um snapshot dos dados e preço. Administradores aprovam a solicitação para gerar contrato e locações. O pagamento registra um estado demonstrativo e nunca solicita dados financeiros reais. Restam telas de gestão geral, ciclo de manutenção e etapas adicionais de contrato.

## Requisitos

- JDK 21
- MySQL 8 compatível com o esquema em `Wattron.sql`
- Maven Wrapper incluído

Crie o banco e carregue o esquema/dados de demonstração:

```sql
SOURCE Wattron.sql;
```

Configure `WATTRON_DB_URL`, `WATTRON_DB_USER` e `WATTRON_DB_PASSWORD` no ambiente. Os valores padrão apontam para um MySQL local e não incluem senha. Não use credenciais reais no repositório. Para executar:

```powershell
./mvnw.cmd spring-boot:run
```

A aplicação fica em `http://localhost:8080`. O SQL não cria uma senha administrativa padrão; crie a conta inicial por um processo controlado e grave apenas um hash BCrypt em `usuarios.senha_hash`.

## Compilar e testar

```powershell
./mvnw.cmd test
./mvnw.cmd package
```

Os testes atuais cobrem cálculos, cadastro, validação de endereços, orçamento→contrato→pagamento, cancelamento com estorno, devoluções, manutenção, administração do catálogo e permissões de contas, além de telas públicas e privadas. A integração roda em H2 no modo MySQL; o banco MySQL deve estar disponível para validar o esquema de produção e o dialeto em uso real.

## Próximas frentes

1. Ampliar os testes web de segurança e validar o provisionamento inicial do administrador.
2. Preparar a demonstração final com contas e dados de exemplo documentados.
3. Validar esquema e consultas contra MySQL real e documentar a implantação.

As telas PHP continuam recuperáveis e executáveis no ambiente legado; a migração é incremental para permitir comparação e preservar o trabalho da equipe original.
