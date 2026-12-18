# Wattron

Projeto acadêmico desenvolvido em equipe para apoiar uma empresa de equipamentos de mecatrônica industrial. O produto conecta clientes e equipe administrativa em jornadas de catálogo, orçamentos, contratos e suporte. Os créditos e a implementação original em PHP foram preservados nas pastas `ADMINISTRADOR/`, `CLIENTE/`, `GLOBAIS/` e `PARTES/` enquanto a migração incremental para Java avança.

## Estado da migração

A aplicação Java usa Java 25, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, Spring Security e MySQL. Inclui cadastro e login, catálogo público, painel do cliente, orçamentos com reserva de estoque, contratos e pagamentos demonstrativos, gestão administrativa de usuários/categorias/equipamentos, manutenção e suporte por chamados. O esquema de referência e dados demonstrativos ficam em `Wattron.sql`; o Hibernate valida o esquema existente em vez de alterá-lo automaticamente.

Fluxos disponíveis: navegador → controladores MVC → serviços → repositórios JPA → banco → modelos Thymeleaf. Orçamentos pendentes reservam estoque por 30 minutos e armazenam um snapshot dos dados e preço. Administradores aprovam, iniciam, cancelam e encerram contratos; o ciclo de manutenção também afeta a disponibilidade. Pagamentos são simulados e não coletam dados financeiros reais. O cadastro público cria somente clientes; o painel controla contas e protege o último administrador ativo.

## Requisitos

- JDK 25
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

A aplicação fica em `http://localhost:8080`. Para criar o primeiro administrador, configure temporariamente `WATTRON_BOOTSTRAP_ADMIN_NAME`, `WATTRON_BOOTSTRAP_ADMIN_EMAIL` e `WATTRON_BOOTSTRAP_ADMIN_PASSWORD` no ambiente antes do primeiro início. A senha precisa ter ao menos 16 caracteres; a aplicação grava somente o hash BCrypt e não cria senha padrão. O bootstrap só cria a conta quando ainda não existe administrador ativo; depois remova os três valores. O arquivo `.env` é ignorado pelo Git.

## Compilar e testar

```powershell
./mvnw.cmd test
./mvnw.cmd package
```

Os testes atuais cobrem cálculos, cadastro, validação de endereços, orçamento→contrato→pagamento, cancelamento com estorno, devoluções, manutenção, administração do catálogo e permissões de contas, além de telas públicas e privadas. A integração roda em H2 no modo MySQL; o banco MySQL deve estar disponível para validar o esquema de produção e o dialeto em uso real.

## Validações pendentes

1. Validar esquema, consultas e fluxos contra MySQL real; os testes automatizados usam H2 em modo MySQL.
2. Fazer uma verificação manual com leitor de tela e nos navegadores-alvo.

O relatório de implementação, incluindo funcionalidades entregues e limitações, está em `docs/RELATORIO-IMPLEMENTACAO.md`.

As telas PHP continuam recuperáveis e executáveis no ambiente legado para permitir comparação e preservar o trabalho da equipe original.
