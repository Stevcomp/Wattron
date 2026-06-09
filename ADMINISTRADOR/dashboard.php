<?php
session_start();
require_once '../GLOBAIS/conexao.php';

// CARDS
$totalMaquinasTrabalho = $pdo->query("
    SELECT COUNT(*)
    FROM equipamentos
    WHERE status = 'alugada'
")->fetchColumn();

$totalMaquinasDisponiveis = $pdo->query("
    SELECT COUNT(*)
    FROM equipamentos
    WHERE status = 'disponivel'
")->fetchColumn();

$totalLocacoesAtivas = $pdo->query("
    SELECT COUNT(*)
    FROM locacoes
    WHERE status = 'ativa'
")->fetchColumn();

$totalManutencao = $pdo->query("
    SELECT COUNT(*)
    FROM equipamentos
    WHERE status = 'manutencao'
")->fetchColumn();


// =======================
// 🔥 CONTRATOS (NOVO)
// =======================
$stmt = $pdo->prepare("
    SELECT
        ct.id_contrato,
        ct.nome_contrato,
        ct.status,
        c.nome_cliente
    FROM contratos ct
    INNER JOIN clientes c
        ON c.id_cliente = ct.id_cliente
    ORDER BY ct.id_contrato DESC
    LIMIT 10
");

$stmt->execute();
$ultimosContratos = $stmt->fetchAll();


// ALERTAS
$alertas = [];

$stmt = $pdo->query("
    SELECT modelo
    FROM equipamentos
    WHERE horas_manutencao - horas_atuais <= 20
");

foreach ($stmt->fetchAll() as $equipamento) {
    $alertas[] = [
        'icone' => 'engineering',
        'texto' => $equipamento['modelo'] . ' próxima da manutenção'
    ];
}

$stmt = $pdo->query("
    SELECT nome_contrato
    FROM contratos
    WHERE status = 'ativo'
    AND data_vencimento <= DATE_ADD(CURDATE(), INTERVAL 7 DAY)
");

foreach ($stmt->fetchAll() as $contrato) {
    $alertas[] = [
        'icone' => 'schedule',
        'texto' => $contrato['nome_contrato'] . ' vence em breve'
    ];
}

if (
    !isset($_SESSION['tipo']) ||
    $_SESSION['tipo'] != 'admin'
) {
    header("Location: ../GLOBAIS/login.php");
    exit();
}
?>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Wattron Admin</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/ADMINISTRADOR/dashboard.css">
</head>

<body>

    <nav>
        <a class="logo-redirecionar" href="../GLOBAIS/homepage.html">
            <img src="../../IMAGENS/logo-ofc.png" class="imglogo-nav">
            <img src="../../IMAGENS/logotipo.png" class="imglogotipo-nav">
        </a>

        <ul class="nav-itens">

            <li><a href="./dashboard.php" class="nav-item">
                    <span class="material-symbols-outlined">format_list_bulleted</span>
                    <p class="text-nav-item">Painel Geral</p>
                </a></li>

            <li><a href="./maquinas.php" class="nav-item">
                    <span class="material-symbols-outlined">precision_manufacturing</span>
                    <p class="text-nav-item">Máquinas</p>
                </a></li>

            <li><a href="./contratos.php" class="nav-item">
                    <span class="material-symbols-outlined">article</span>
                    <p class="text-nav-item">Contratos</p>
                </a></li>

            <li><a href="./usuarios.php" class="nav-item">
                    <span class="material-symbols-outlined">group</span>
                    <p class="text-nav-item">Clientes</p>
                </a></li>

            <li><a href="./perfil.php" class="nav-item">
                    <span class="material-symbols-outlined">account_circle</span>
                    <p class="text-nav-item">Perfil</p>
                </a></li>

            <li><a href="../GLOBAIS/login.php" class="nav-item">
                    <span class="material-symbols-outlined">logout</span>
                    <p class="text-nav-item">Sair</p>
                </a></li>

        </ul>
    </nav>

    <main>

        <section class="container-maquinas-horas">

            <h1 class="title-section">Visão geral:</h1>

            <div class="cards-dashboard">

                <div class="card-visaogeral">
                    <div class="card-top">
                        <span class="material-symbols-outlined visaogeral-icon">precision_manufacturing</span>
                        <h2><?= $totalMaquinasTrabalho ?></h2>
                    </div>
                    <p>Total de Máquinas em Trabalho</p>
                </div>

                <div class="card-visaogeral">
                    <div class="card-top">
                        <span class="material-symbols-outlined visaogeral-icon">inventory_2</span>
                        <h2><?= $totalMaquinasDisponiveis ?></h2>
                    </div>
                    <p>Total de Máquinas Disponíveis</p>
                </div>

                <div class="card-visaogeral">
                    <div class="card-top">
                        <span class="material-symbols-outlined visaogeral-icon">handshake</span>
                        <h2><?= $totalLocacoesAtivas ?></h2>
                    </div>
                    <p>Locações Ativas</p>
                </div>

                <div class="card-visaogeral alerta">
                    <div class="card-top">
                        <span class="material-symbols-outlined visaogeral-icon">warning</span>
                        <h2><?= $totalManutencao ?></h2>
                    </div>
                    <p>Manutenção</p>
                </div>

            </div>

        </section>

        <section class="grid-containeres-dashboard">

            <section class="container-dashboard">

                <h1 class="title-section">Últimos contratos:</h1>

                <table>

                    <thead>
                        <tr>
                            <th>Contrato</th>
                            <th>Cliente</th>
                            <th>Status</th>
                            <th>Detalhes</th>
                        </tr>
                    </thead>

                    <tbody>

                        <?php foreach ($ultimosContratos as $contrato): ?>

                            <tr>

                                <td>
                                    <?= htmlspecialchars($contrato['nome_contrato']) ?>
                                </td>

                                <td>
                                    <?= htmlspecialchars($contrato['nome_cliente']) ?>
                                </td>

                                <td>

                                    <?php if ($contrato['status'] == 'ativo'): ?>

                                        <span class="status ativo">
                                            Ativo
                                        </span>

                                    <?php elseif ($contrato['status'] == 'vencido'): ?>

                                        <span class="status alerta-status">
                                            Vencido
                                        </span>

                                    <?php else: ?>

                                        <span class="status manutencao">
                                            Inativo
                                        </span>

                                    <?php endif; ?>

                                </td>

                                <td>

                                    <a href="detalhes-contrato.php?id=<?= $contrato['id_contrato'] ?>"
                                        class="link-detalhes-contrato">

                                        <span class="material-symbols-outlined">
                                            open_in_new
                                        </span>

                                    </a>

                                </td>

                            </tr>

                        <?php endforeach; ?>

                    </tbody>

                </table>

            </section>

            <section class="container-dashboard">

                <h1 class="title-section">Alertas do sistema:</h1>

                <div class="container-dashboard-cards">

                    <?php if (empty($alertas)): ?>
                        <div class="card-dashboard-alerta">
                            <span class="material-symbols-outlined">check_circle</span>
                            <p>Nenhum alerta ativo</p>
                        </div>
                    <?php else: ?>
                        <?php foreach ($alertas as $alerta): ?>
                            <div class="card-dashboard-alerta">
                                <span class="material-symbols-outlined"><?= $alerta['icone'] ?></span>
                                <p><?= $alerta['texto'] ?></p>
                            </div>
                        <?php endforeach; ?>
                    <?php endif; ?>

                </div>

            </section>

        </section>

    </main>

</body>

</html>