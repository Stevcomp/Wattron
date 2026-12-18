# Relatório técnico de implementação

Atualizado em 18/12/2026. Aplicação monolítica Java 21/Spring Boot 4.2.0 com MVC, Security, Thymeleaf, Spring Data JPA/Hibernate, MySQL e Maven. A demonstração pública independente reside em `docs/`.

## Implementado

- Cadastro de cliente, autenticação por sessão, BCrypt, perfis e bootstrap seguro do primeiro administrador via ambiente.
- Catálogo, gestão administrativa de categorias/equipamentos, orçamento com snapshot de preço, reserva temporária e cálculo de diárias.
- Retirada com frete zero; entrega com distância estimada informada e tarifa inicial de R$ 6,75/km.
- Aprovação, contrato, pagamento demonstrativo, manutenção e suporte.
- Pedido de devolução pelo cliente e confirmação administrativa; a disponibilidade é liberada após confirmação.
- Demonstração estática em `docs/index.html`, CSS e JS, preparada para hospedagem estática Vercel.

## Validação executada nesta revisão

`.\mvnw.cmd clean test`: BUILD SUCCESS, 30 testes, 0 falhas, 0 erros, 0 ignorados; Java 21.0.13.1, Spring Boot 4.2.0, compilação release 21. Os testes usam H2 em modo MySQL.

## Pendências de validação

- Importação do SQL e mapeamento contra MySQL/MariaDB real não foram executados.
- Auditoria manual com leitor de tela/navegadores e publicação externa da demo não realizadas.
- Exportação CSV, relatórios imprimíveis e indicadores detalhados permanecem fora da implementação atual.
- O legado PHP permanece na árvore para preservar material acadêmico; não é requisito de runtime Java. Remoção requer inventário final de recursos e conferência de créditos.
