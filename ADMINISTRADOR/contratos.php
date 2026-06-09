<?php
session_start();
require_once "../GLOBAIS/conexao.php";

/* =========================
   PAGINAÇÃO
========================= */
$itens_por_pagina = 10;
$pagina = isset($_GET['pagina']) ? (int) $_GET['pagina'] : 1;
if ($pagina < 1)
    $pagina = 1;

$offset = ($pagina - 1) * $itens_por_pagina;

/* =========================
   LISTA CONTRATOS + CLIENTE
========================= */
$stmt = $pdo->prepare("
    SELECT 
        c.*,
        cl.nome_cliente,
        cl.cpf,
        cl.cnpj
    FROM contratos c
    INNER JOIN clientes cl ON cl.id_cliente = c.id_cliente
    ORDER BY c.id_contrato DESC
    LIMIT :limit OFFSET :offset
");

$stmt->bindValue(':limit', $itens_por_pagina, PDO::PARAM_INT);
$stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
$stmt->execute();

$contratos = $stmt->fetchAll();

/* =========================
   TOTAL DE PÁGINAS
========================= */
$total = $pdo->query("SELECT COUNT(*) FROM contratos")->fetchColumn();
$total_paginas = ceil($total / $itens_por_pagina);

/* =========================
   CARDS (DADOS REAIS)
========================= */
$total_ativos = $pdo->query("SELECT COUNT(*) FROM contratos WHERE status='ativo'")->fetchColumn();
$total_atrasados = $pdo->query("SELECT COUNT(*) FROM contratos WHERE status='atrasado'")->fetchColumn();
$total_manutencao = $pdo->query("SELECT COUNT(*) FROM contratos WHERE status='manutencao'")->fetchColumn();
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/ADMINISTRADOR/contratos.css">
</head>

<body>

    <!-- ================= NAV ================= -->
    <nav>
        <a class="logo-redirecionar" href="../GLOBAIS/homepage.html">
            <img src="../../IMAGENS/logo-ofc.png" class="imglogo-nav">
            <img src="../../IMAGENS/logotipo.png" class="imglogotipo-nav">
        </a>

        <ul class="nav-itens">
            <li><a href="./dashboard.php" class="nav-item"><span
                        class="material-symbols-outlined">format_list_bulleted</span>
                    <p>Painel Geral</p>
                </a></li>
            <li><a href="./maquinas.php" class="nav-item"><span
                        class="material-symbols-outlined">precision_manufacturing</span>
                    <p>Máquinas</p>
                </a></li>
            <li><a href="./contratos.php" class="nav-item"><span class="material-symbols-outlined">article</span>
                    <p>Contratos</p>
                </a></li>
            <li><a href="./usuarios.php" class="nav-item"><span class="material-symbols-outlined">group</span>
                    <p>Clientes</p>
                </a></li>
            <li><a href="./perfil.php" class="nav-item"><span class="material-symbols-outlined">account_circle</span>
                    <p>Perfil</p>
                </a></li>
            <li><a href="login.php" class="nav-item"><span class="material-symbols-outlined">logout</span>
                    <p>Sair</p>
                </a></li>
        </ul>
    </nav>

    <main>

        <!-- ================= CARDS ================= -->
        <section class="container-maquinas-horas">

            <h1 class="title-contratos">Visão geral:</h1>

            <div class="cards-dashboard">

                <div class="card-visaogeral">
                    <h2><?= $total ?></h2>
                    <p>Contratos Cadastrados</p>
                </div>

                <div class="card-visaogeral">
                    <h2><?= $total_ativos ?></h2>
                    <p>Contratos Ativos</p>
                </div>

                <div class="card-visaogeral">
                    <h2><?= $total_atrasados ?></h2>
                    <p>Contratos Atrasados</p>
                </div>

                <div class="card-visaogeral">
                    <h2><?= $total_manutencao ?></h2>
                    <p>Em Manutenção</p>
                </div>

            </div>
        </section>

        <!-- ================= TABELA ================= -->
        <section class="container-principal">

            <h1 class="title-contratos">Contratos existentes:</h1>

            <table>

                <thead>
                    <tr>
                        <th>Nome do Contrato</th>
                        <th>Status</th>
                        <th>Cliente</th>
                        <th>Documento</th>
                        <th>Data de Início</th>
                        <th>Data de Vencimento</th>
                        <th>Detalhes</th>
                    </tr>
                </thead>

                <tbody>

                    <?php foreach ($contratos as $c): ?>

                        <tr>

                            <!-- CONTRATO -->
                            <td>
                                <span class="text-nomecontrato">
                                    <?= htmlspecialchars($c['nome_contrato']) ?>
                                </span>
                            </td>

                            <!-- STATUS -->
                            <td>
                                <?php if ($c['status'] == 'ativo'): ?>
                                    <span class="status ativo">Ativo</span>

                                <?php elseif ($c['status'] == 'atrasado'): ?>
                                    <span class="status alerta-status">Atrasado</span>

                                <?php elseif ($c['status'] == 'manutencao'): ?>
                                    <span class="status manutencao">Manutenção</span>

                                <?php else: ?>
                                    <span class="status">Inativo</span>
                                <?php endif; ?>
                            </td>

                            <!-- CLIENTE -->
                            <td>
                                <span class="text-nomecontrato">
                                    <?= htmlspecialchars($c['nome_cliente']) ?>
                                </span>
                            </td>

                            <!-- CPF / CNPJ -->
                            <td>
                                <span class="text-nomecontrato">
                                    <?php
                                    if (!empty($c['cnpj'])) {
                                        echo "CNPJ: " . htmlspecialchars($c['cnpj']);
                                    } else {
                                        echo "CPF: " . htmlspecialchars($c['cpf']);
                                    }
                                    ?>
                                </span>
                            </td>

                            <!-- DATA INÍCIO -->
                            <td>
                                <span class="text-datainicio">
                                    <?= date('d/m/Y', strtotime($c['data_inicio'])) ?>
                                </span>
                            </td>

                            <!-- DATA VENCIMENTO -->
                            <td>
                                <span class="text-datafim">
                                    <?= date('d/m/Y', strtotime($c['data_vencimento'])) ?>
                                </span>
                            </td>

                            <!-- DETALHES -->
                            <td>
                                <a href="detalhesContrato.php?id=<?= $c['id_contrato'] ?>" class="link-detalhes-contrato">
                                    <span class="material-symbols-outlined">open_in_new</span>
                                </a>
                            </td>

                        </tr>

                    <?php endforeach; ?>

                </tbody>
            </table>

            <!-- ================= PAGINAÇÃO ================= -->
            <div style="margin-top:20px; display:flex; gap:8px;">

                <?php for ($i = 1; $i <= $total_paginas; $i++): ?>

                    <a href="?pagina=<?= $i ?>">
                        <?= $i ?>
                    </a>

                <?php endfor; ?>

            </div>

        </section>

    </main>

</body>

</html>