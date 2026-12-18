# Relatório de implementação do Wattron

**Data:** 18/12/2026

**Branch de trabalho:** `master`
**Objetivo:** migrar a aplicação PHP para Java 21 com Spring Boot, mantendo o legado recuperável e preservando os créditos da equipe original.

## Estado da entrega

A aplicação Java está implementada, empacotada e coberta pelos testes automatizados disponíveis. O código PHP original continua no repositório. A validação final contra um servidor MySQL real permanece pendente porque este ambiente não tem MySQL nem Docker instalados; os testes de integração usam H2 em modo compatível com MySQL.

## Escopo implementado

1. **Projeto e arquitetura:** aplicação organizada em controladores MVC, formulários/DTOs, serviços, entidades e repositórios Spring Data JPA. Fluxo principal: navegador → controlador → serviço → repositório JPA → banco → modelo Thymeleaf.
2. **Build:** Maven Wrapper configurado para Maven 3.10.3 e repositório local do projeto em `.tools/m2repo`.
3. **Java:** compilação configurada para Java 21.
4. **Dados:** `Wattron.sql` contém o esquema de referência para usuários, clientes, endereços, catálogo, orçamentos, itens, contratos, locações, pagamentos, manutenção e suporte. O Hibernate usa `ddl-auto=validate`.
5. **Segurança:** autenticação por sessão, senhas BCrypt, perfis de cliente e administrador, proteção CSRF, validação no servidor e proteção contra suspensão do último administrador ativo. O primeiro administrador é provisionado por variáveis temporárias de ambiente, sem senha padrão.
6. **Interface:** páginas institucionais, login e cadastro, catálogo e detalhes, áreas do cliente e administrativa. O CSS compartilhado concentra tokens e componentes visuais; os layouts se adaptam a telas pequenas.
7. **Fluxos comerciais:** cliente solicita orçamento com período, endereço e quantidade; o sistema calcula valores, valida estoque e reserva unidades por 30 minutos. A aprovação administrativa gera contrato e locações.
8. **Operação:** pagamentos demonstrativos, acompanhamento de contratos e devoluções, manutenção que reduz a disponibilidade, gestão administrativa do catálogo e chamados de suporte com respostas privadas.
9. **Demonstração:** categorias e equipamentos fictícios estão no SQL. O produto permite percorrer os fluxos de cliente e administração com uma conta inicial provisionada por ambiente.
10. **Acessibilidade:** páginas em português com regiões semânticas, rótulos de formulário, estados de erro/status, movimento reduzido e atalho de teclado “Pular para o conteúdo” nas 30 páginas. Os campos de texto também recebem foco visível.
11. **Legado e créditos:** arquivos PHP e créditos existentes foram mantidos; a migração não removeu a versão original.
12. **Documentação:** `README.md` cobre requisitos, execução, banco, testes e configuração do administrador inicial; este relatório registra a integração e suas limitações.

## Validação executada

- **JDK:** `21.0.13.1`.
- **Maven Wrapper:** `3.10.3`.
- **Comando:** PowerShell: `.\mvnw.cmd clean package`; Linux/macOS: `./mvnw clean package`.
- **Resultado:** `BUILD SUCCESS`; 30 testes executados, 0 falhas, 0 erros e 0 ignorados.
- **Banco dos testes:** H2 em memória (`jdbc:h2:mem:wattron`).
- **Artefato:** `target/wattron-1.0.0-SNAPSHOT.jar`.
- **Acessibilidade estática:** verificação confirmou atalho e destino principal em todos os 30 templates; `git diff --check` sem erros.

## Limitações que ainda precisam de validação externa

- **MySQL real:** não foi possível executar o SQL nem validar o mapeamento JPA contra um servidor real neste ambiente. H2 não garante compatibilidade total de dialeto, índices e comportamento transacional. Ao disponibilizar MySQL, executar o script `Wattron.sql`, iniciar a aplicação com `WATTRON_DB_URL`, `WATTRON_DB_USER` e `WATTRON_DB_PASSWORD` configurados e validar os fluxos de orçamento, contrato, manutenção e suporte.
- **Acessibilidade manual:** as melhorias foram verificadas no código e na compilação; não houve sessão com leitor de tela nem auditoria manual entre navegadores.
- **Dados reais externos:** canais de contato e integração financeira permanecem demonstrativos; o produto não envia pagamentos reais nem inventa dados de contato da empresa.

## Como executar

1. Configure um MySQL com o esquema de `Wattron.sql` e defina `WATTRON_DB_URL`, `WATTRON_DB_USER` e `WATTRON_DB_PASSWORD`.
2. Para criar o primeiro administrador, defina temporariamente `WATTRON_BOOTSTRAP_ADMIN_NAME`, `WATTRON_BOOTSTRAP_ADMIN_EMAIL` e `WATTRON_BOOTSTRAP_ADMIN_PASSWORD`. A senha exige ao menos 16 caracteres e até 72 bytes UTF-8. Remova as três variáveis após o primeiro início.
3. No PowerShell, execute `.\mvnw.cmd spring-boot:run` ou gere o pacote com `.\mvnw.cmd clean package`. Em Linux/macOS, use `./mvnw spring-boot:run` ou `./mvnw clean package`.
