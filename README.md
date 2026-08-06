# WATTRON ⚙️

WATTRON é um projeto acadêmico desenvolvido em equipe. Trata-se de um sistema web para uma empresa especializada na venda de peças de mecatrônica industrial. A plataforma foi projetada para conectar clientes e a empresa, oferecendo gerenciamento de equipamentos, orçamentos e contratos.

## 🚀 Funcionalidades

- **Área do Cliente (`/CLIENTE`)**: Painel de controle (dashboard), gerenciamento de perfil, acompanhamento de contratos e acionamento de suporte.
- **Área do Administrador (`/ADMINISTRADOR`)**: Interface para gerenciamento de fluxo da empresa.
- **Sistema Comercial (`/GLOBAIS`)**: 
  - Criação e acompanhamento de orçamentos.
  - Processamento de pagamentos.
  - Exibição de catálogo de máquinas.
- **Autenticação**: Sistema de login para controle de acesso seguro ao sistema.

## 🛠️ Tecnologias Utilizadas

- **Backend**: PHP
- **Frontend**: HTML5, CSS3
- **Banco de Dados**: MySQL (conexões gerenciadas via `conexao.php`)

## 📁 Estrutura do Projeto

O projeto está organizado nas seguintes pastas principais:
- `ADMINISTRADOR/`: Páginas e lógicas restritas aos administradores do sistema.
- `CLIENTE/`: Interface e painel de uso exclusivo dos clientes (dashboard, perfil, suporte, contratos).
- `GLOBAIS/`: Arquivos essenciais do sistema, como tela inicial (homepage), tela de login, cadastro, orçamentos e estilos CSS globais.
- `PARTES/`: Componentes reutilizáveis da interface gráfica.

## 💻 Como Executar Localmente

Para rodar este projeto na sua máquina, você precisará de um ambiente de desenvolvimento local como o **XAMPP**, **WAMP**, ou **Laragon**.

1. Inicie os módulos **Apache** e **MySQL** no seu servidor local.
2. Clone o repositório dentro do diretório público do seu servidor (ex: pasta `htdocs` no XAMPP ou `www` no WAMP):
   ```bash
   git clone https://github.com/miglizz08/WATTRON.git
   ```
3. Acesse a pasta do banco de dados (se houver um arquivo `.sql` exportado) e importe no seu gerenciador do MySQL (como phpMyAdmin).
4. Verifique e ajuste as credenciais de acesso ao banco de dados no arquivo `/GLOBAIS/conexao.php`.
5. Acesse o projeto através do navegador:
   ```
   http://localhost/WATTRON/GLOBAIS/homepage.php
   ```

## 🎓 Sobre o Projeto
Este repositório contém o código-fonte de um trabalho acadêmico. Ele demonstra a aplicação prática de desenvolvimento web full-stack focado em regras de negócio para a indústria de mecatrônica.
