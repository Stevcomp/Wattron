<!DOCTYPE html>
<html lang="pt-BR">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Central de Ajuda & Suporte</title>

    <link rel="stylesheet" href="reset.css">
    <link rel="stylesheet" href="variaveis.css">
    <link rel="stylesheet" href="globais.css">
    <link rel="stylesheet" href="contato.css">
</head>

<body>

    <?php include 'header.php'; ?>

    <main class="container">

        <div class="status-alert">
            <span class="status-dot"></span>
            <span><strong>Status do Sistema:</strong> Todos os servidores e máquinas operando normalmente.</span>
        </div>

        <div class="page-header">
            <h1 class="title">Central de Ajuda & Suporte</h1>
            <p class="subtitle">Abra um chamado técnico para manutenção de máquinas ou problemas de acesso.</p>
        </div>

        <div class="dashboard-grid">

            <div class="card">
                <h2 class="card-title">Abrir Novo Chamado</h2>
                <form action="#" method="POST">

                    <div class="form-group">
                        <label class="label" for="maquina">Equipamento / Máquina Afetada</label>
                        <select id="maquina" class="input-field" required>
                            <option value="">Selecione a máquina com problema...</option>
                            <option value="maq-01">Máquina Terminal 01 (Produção)</option>
                            <option value="maq-02">Máquina Servidor Central</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="label" for="prioridade">Nível de Urgência</label>
                        <select id="prioridade" class="input-field" required>
                            <option value="baixa">Baixa (Dúvidas ou melhorias)</option>
                            <option value="media">Média (Instabilidade leve)</option>
                            <option value="alta">Alta (Máquina parada / Operação afetada)</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="label" for="descricao">Descrição do Incidente</label>
                        <textarea id="descricao" class="input-field"
                            placeholder="Informe códigos de erro ou comportamentos incomuns..." required></textarea>
                    </div>

                    <button type="submit" class="button btn-danger">
                        Registrar Chamado Técnico
                    </button>
                </form>
            </div>

            <div class="sidebar-wrapper">
                <div class="card">
                    <h3 class="card-title">Plantão 24h</h3>
                    <p>Para incidentes críticos de servidores de banco de dados:</p>
                    <p style="font-size: 1.3rem; color: #ef4444; font-weight: bold; margin-top: 0.5rem;">0800-XXX-XXXX
                    </p>
                </div>

                <div class="card">
                    <h3 class="card-title">Documentação</h3>
                    <p>Antes de abrir o chamado, verifique os Manuais das Máquinas na aba de documentação geral.</p>
                    <a href="#" class="link">Ir para Manuais →</a>
                </div>
            </div>

        </div>
    </main>

</body>

</html>