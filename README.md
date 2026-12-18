# Wattron

Projeto acadêmico desenvolvido em equipe para apoiar uma empresa de equipamentos de mecatrônica industrial. O produto conecta clientes e equipe administrativa em jornadas de catálogo, orçamentos, contratos e suporte. Os créditos e a implementação original em PHP foram preservados nas pastas `ADMINISTRADOR/`, `CLIENTE/`, `GLOBAIS/` e `PARTES/` enquanto a migração incremental para Java avança.

## Estado da migração

A aplicação Java usa Java 21, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, Spring Security e MySQL. A estrutura atual tem entidades de usuário, cliente, endereço, categoria e equipamento, repositórios, autenticação por sessão e a primeira versão do catálogo público. O esquema de referência e dados demonstrativos ficam em `Wattron.sql`; o Hibernate valida o esquema existente em vez de alterá-lo automaticamente.

Fluxo disponível: navegador → `CatalogoController` → `EquipamentoRepository`/`CategoriaRepository` → MySQL → modelos Thymeleaf. Cadastro e autenticação já têm serviço, DTO validável e `UserDetailsService`; as áreas de orçamento, pagamento, contrato, suporte e manutenção ainda estão em migração.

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

Os testes atuais cobrem cálculos de diárias, frete, subtotal e período inválido. O banco MySQL deve estar disponível para validar o esquema e iniciar a aplicação.

## Próximas frentes

1. Completar cadastro, área do cliente e autorização por propriedade dos dados.
2. Implementar orçamento com snapshot de preços e disponibilidade transacional.
3. Implementar administração, contratos, pagamentos simulados, manutenção e suporte.
4. Ampliar testes web/integrados e documentação operacional.

As telas PHP continuam recuperáveis e executáveis no ambiente legado; a migração é incremental para permitir comparação e preservar o trabalho da equipe original.
