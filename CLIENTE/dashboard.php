<?php

session_start();

require_once '../GLOBAIS/conexao.php';
require_once '../GLOBAIS/crud.php';

if (!isset($_SESSION['tipo']) || $_SESSION['tipo'] != 'cliente') {
    header("Location: ../GLOBAIS/login.php");
    exit();
}

$idCliente = $_SESSION['id_cliente'];

$cliente = read($pdo, 'clientes', 'id_cliente = ?', [$idCliente]);

// LOCAÇÕES
$stmt = $pdo->prepare("
    SELECT l.*, e.modelo, e.imagem, e.horas_totais, e.horas_atuais, e.marca
    FROM locacoes l
    INNER JOIN equipamentos e ON l.id_maquinas = e.id_maquinas
    WHERE l.id_cliente = ?
    ORDER BY l.data_limite ASC
    LIMIT 4
");
$stmt->execute([$idCliente]);
$locacoes = $stmt->fetchAll();

// CONTRATOS
$stmt = $pdo->prepare("
    SELECT *
    FROM contratos
    WHERE id_cliente = ?
    ORDER BY data_vencimento ASC
");
$stmt->execute([$idCliente]);
$contratos = $stmt->fetchAll();

// PAGAMENTOS
$stmt = $pdo->prepare("
    SELECT *
    FROM pagamentos
    WHERE id_cliente = ?
    ORDER BY data_pagamento DESC
");
$stmt->execute([$idCliente]);
$pagamentos = $stmt->fetchAll();

// MANUTENÇÕES
$stmt = $pdo->prepare("
    SELECT *
    FROM equipamentos
    WHERE (horas_manutencao - horas_atuais) <= 20
    ORDER BY horas_atuais DESC
    LIMIT 4
");
$stmt->execute();
$manutencoes = $stmt->fetchAll();

?>

<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/CLIENTE/dashboard.css">
</head>

<body>

    <nav>
        <a class="logo-redirecionar" href="../GLOBAIS/homepage.html">
            <img src="../../IMAGENS/logo-ofc.png" class="imglogo-nav">
            <img src="../../IMAGENS/logotipo.png" class="imglogotipo-nav">
        </a>

        <ul class="nav-itens">
            <li><a href="./dashboard.html" class="nav-item">
                    <span class="material-symbols-outlined">format_list_bulleted</span>
                    <p>Painel Geral</p>
                </a></li>

            <li><a href="./contratos.html" class="nav-item">
                    <span class="material-symbols-outlined">article</span>
                    <p>Contratos</p>
                </a></li>

            <li><a href="./suporte.html" class="nav-item">
                    <span class="material-symbols-outlined">support_agent</span>
                    <p>Suporte</p>
                </a></li>

            <li><a href="./perfil.php" class="nav-item">
                    <span class="material-symbols-outlined">account_circle</span>
                    <p>Perfil</p>
                </a></li>

            <li><a href="login.php" class="nav-item">
                    <span class="material-symbols-outlined">logout</span>
                    <p>Sair</p>
                </a></li>
        </ul>
    </nav>

    <main>

        <!-- ================= LOCAÇÕES ================= -->
        <section class="container-maquinas-horas">

            <h1 class="title-maquinas-horas">Minhas locações:</h1>

            <div class="container-cards-maquinas-horas">
                <div class="grid-cards-maquinas-horas">

                    <?php if (empty($locacoes)): ?>
                        <div class="card-maquinas-horas">
                            <p>Nenhuma locação encontrada.</p>
                        </div>
                    <?php else: ?>

                        <?php foreach ($locacoes as $locacao): ?>

                            <?php
                            $horasRestantes = $locacao['horas_totais'] - $locacao['horas_atuais'];
                            $alerta = $horasRestantes <= 20;
                            ?>

                            <div class="card-maquinas-horas">

                                <p><?= htmlspecialchars($locacao['modelo']) ?></p>

                                <img src="<?= !empty($locacao['imagem']) ? $locacao['imagem'] : '../../IMAGENS/sem-imagem.png' ?>"
                                    class="img-maquinas-horas">

                                <p class="info-maquina-horas">Horas restantes alocadas:</p>

                                <div class="container-fracao-maquina-horas">
                                    <div class="variavel-maquina-horas">

                                        <?php if ($alerta): ?>
                                            <p class="fracao-maquina-horas texto-vermelho">
                                                <?= $horasRestantes ?>
                                            </p>
                                        <?php else: ?>
                                            <p class="fracao-maquina-horas">
                                                <?= $horasRestantes ?>
                                            </p>
                                        <?php endif; ?>

                                        <p class="barra-fracao-maquina-horas">/</p>

                                        <p class="fracao-maquina-horas">
                                            <?= $locacao['horas_totais'] ?>
                                        </p>
                                    </div>

                                    <p><strong>HORAS</strong></p>
                                </div>

                            </div>

                        <?php endforeach; ?>

                    <?php endif; ?>

                </div>
            </div>
        </section>

        <!-- ================= GRID CONTRATOS + PAGAMENTOS ================= -->
        <section class="grid-containeres-dashboard">

            <!-- CONTRATOS -->
            <section class="container-dashboard">

                <h1 class="title-contratos">Meus contratos:</h1>

                <table>
                    <thead>
                        <tr>
                            <th>Nome</th>
                            <th>Status</th>
                            <th>Detalhes</th>
                        </tr>
                    </thead>

                    <tbody>
                        <?php foreach ($contratos as $c): ?>

                            <?php
                            $statusClass = match ($c['status']) {
                                'ativo' => 'ativo',
                                'atrasado' => 'alerta-status',
                                default => 'manutencao'
                            };
                            ?>

                            <tr>
                                <td><?= htmlspecialchars($c['nome_contrato']) ?></td>

                                <td>
                                    <span class="status <?= $statusClass ?>">
                                        <?= ucfirst($c['status']) ?>
                                    </span>
                                </td>

                                <td>
                                    <a href="#" class="link-detalhes-contrato">
                                        <span class="material-symbols-outlined">open_in_new</span>
                                    </a>
                                </td>
                            </tr>

                        <?php endforeach; ?>
                    </tbody>
                </table>

            </section>

            <!-- PAGAMENTOS -->
            <section class="container-dashboard">

                <h1 class="title-pagamentos">Meus pagamentos:</h1>

                <div class="aviso">
                    <?php if (empty($pagamentos)): ?>
                        <div class="container-total-maquinas-manutencao nao">
                            <span class="material-symbols-outlined">check_circle</span>
                            <p class="text-total-maquinas-manutencao">Nenhum pagamento vigente</p>
                        </div>
                    <?php endif; ?>
                </div>

                <table>

                    <thead>
                        <tr>
                            <th>Nome do Pagamento</th>
                            <th>Status</th>
                            <th>Detalhes</th>
                        </tr>
                    </thead>

                    <tbody>

                        <?php foreach ($pagamentos as $p): ?>

                            <?php
                            $status = strtolower($p['status']);

                            $class = match ($status) {
                                'pago' => 'ativo',
                                'pendente' => 'alerta-status',
                                default => 'manutencao'
                            };
                            ?>

                            <tr>
                                <td>
                                    <span class="text-nomecontrato">
                                        <?= htmlspecialchars($p['descricao']) ?>
                                    </span>
                                </td>

                                <td>
                                    <span class="status <?= $class ?>">
                                        <?= ucfirst($status) ?>

                                        <?php if ($status == 'pago'): ?>
                                            <span class="material-symbols-outlined status-dashboard-verde">paid</span>
                                        <?php elseif ($status == 'pendente'): ?>
                                            <span class="material-symbols-outlined status-dashboard-amarelo">schedule</span>
                                        <?php else: ?>
                                            <span class="material-symbols-outlined status-dashboard-vermelho">error</span>
                                        <?php endif; ?>

                                    </span>
                                </td>

                                <td>
                                    <a href="#" class="link-detalhes-contrato">
                                        <span class="material-symbols-outlined">open_in_new</span>
                                    </a>
                                </td>
                            </tr>

                        <?php endforeach; ?>

                    </tbody>

                </table>

            </section>

        </section>

        <!-- ================= MANUTENÇÕES ================= -->
        <section class="container-manutencoes">

            <h1 class="title-maquinas-horas">Minhas manutenções:</h1>

            <div class="aviso-manutencao">

                <?php if (count($manutencoes) > 0): ?>
                    <div class="container-total-maquinas-manutencao sim">
                        <span class="material-symbols-outlined">warning</span>
                        <p class="text-total-maquinas-manutencao">
                            <?= count($manutencoes) ?> máquinas próximas da manutenção
                        </p>
                    </div>
                <?php else: ?>
                    <div class="container-total-maquinas-manutencao nao">
                        <span class="material-symbols-outlined">check_circle</span>
                        <p class="text-total-maquinas-manutencao">
                            Nenhuma máquina próxima da manutenção
                        </p>
                    </div>
                <?php endif; ?>

            </div>

            <div class="container-cards-maquinas-horas">
                <div class="grid-cards-maquinas-horas">

                    <?php foreach ($manutencoes as $m): ?>

                        <?php $restante = $m['horas_manutencao'] - $m['horas_atuais']; ?>

                        <div class="card-maquinas-horas">

                            <p><?= htmlspecialchars($m['modelo']) ?></p>

                            <img src="<?= $m['imagem'] ?>" class="img-maquinas-horas">

                            <p class="info-maquina-horas">Horas restantes até manutenção:</p>

                            <div class="container-fracao-maquina-horas">

                                <div class="variavel-maquina-horas">

                                    <p class="fracao-maquina-horas texto-vermelho">
                                        <?= $restante ?>
                                    </p>

                                    <p class="barra-fracao-maquina-horas">/</p>

                                    <p class="fracao-maquina-horas">
                                        <?= $m['horas_manutencao'] ?>
                                    </p>

                                </div>

                                <p><strong>HORAS</strong></p>

                            </div>

                        </div>

                    <?php endforeach; ?>

                </div>
            </div>

        </section>

    </main>

</body>

</html>