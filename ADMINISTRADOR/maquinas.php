<?php
session_start();
require_once '../GLOBAIS/conexao.php';

$categoriasLabel = [
    'terraplanagem' => 'Terraplanagem',
    'perfuracao' => 'Perfuração',
    'movimentacao' => 'Movimentação de Carga',
    'prensagem' => 'Prensagem Industrial',
    'equipamentos-industriais' => 'Equipamentos Industriais'
];

$statusLabel = [
    'disponivel' => 'Disponível',
    'alugada' => 'Em Uso',
    'manutencao' => 'Em Manutenção'
];

// =========================
// CARDS
// =========================
$totalMaquinas = $pdo->query("SELECT COUNT(*) FROM equipamentos")->fetchColumn();

$totalDisponiveis = $pdo->query("
    SELECT COUNT(*) FROM equipamentos WHERE status = 'disponivel'
")->fetchColumn();

$totalTrabalho = $pdo->query("
    SELECT COUNT(*) FROM equipamentos WHERE status = 'alugada'
")->fetchColumn();

$totalManutencao = $pdo->query("
    SELECT COUNT(*) FROM equipamentos WHERE status = 'manutencao'
")->fetchColumn();


// =========================
// FILTROS
// =========================
$busca = $_GET['busca'] ?? '';
$categoria = $_GET['categoria'] ?? '';

// =========================
// PAGINAÇÃO
// =========================
$limite = 12;
$pagina = isset($_GET['pagina']) ? max(1, intval($_GET['pagina'])) : 1;
$offset = ($pagina - 1) * $limite;

// =========================
// SQL BASE
// =========================
$sqlBase = "FROM equipamentos WHERE 1=1";
$params = [];

if (!empty($busca)) {
    $sqlBase .= " AND (descricao_maquina LIKE ? OR modelo LIKE ?)";
    $params[] = "%$busca%";
    $params[] = "%$busca%";
}

if (!empty($categoria)) {
    $sqlBase .= " AND categoria = ?";
    $params[] = $categoria;
}

// =========================
// TOTAL DE REGISTROS
// =========================
$stmtTotal = $pdo->prepare("SELECT COUNT(*) $sqlBase");
$stmtTotal->execute($params);
$totalRegistros = $stmtTotal->fetchColumn();

$totalPaginas = ceil($totalRegistros / $limite);

// =========================
// BUSCA COM PAGINAÇÃO
// =========================
$sql = "
    SELECT *
    $sqlBase
    ORDER BY id_maquinas DESC
    LIMIT $limite OFFSET $offset
";

$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$maquinas = $stmt->fetchAll();
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <title>Wattron - Máquinas</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/ADMINISTRADOR/maquinas.css">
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

        <!-- ========================= -->
        <!-- CARDS -->
        <!-- ========================= -->
        <section class="container-maquinas-horas">

            <h1 class="title-section">Visão geral:</h1>

            <div class="cards-dashboard">

                <div class="card-visaogeral">
                    <div class="card-top">
                        <span class="material-symbols-outlined">construction</span>
                        <h2><?= $totalMaquinas ?></h2>
                    </div>
                    <p>Máquinas Totais</p>
                </div>

                <div class="card-visaogeral">
                    <div class="card-top">
                        <span class="material-symbols-outlined">warehouse</span>
                        <h2><?= $totalDisponiveis ?></h2>
                    </div>
                    <p>Disponíveis</p>
                </div>

                <div class="card-visaogeral">
                    <div class="card-top">
                        <span class="material-symbols-outlined">contract</span>
                        <h2><?= $totalTrabalho ?></h2>
                    </div>
                    <p>Em trabalho</p>
                </div>

                <div class="card-visaogeral alerta">
                    <div class="card-top">
                        <span class="material-symbols-outlined">build</span>
                        <h2><?= $totalManutencao ?></h2>
                    </div>
                    <p>Manutenção</p>
                </div>

            </div>
        </section>

        <!-- ========================= -->
        <!-- FILTRO -->
        <!-- ========================= -->
        <div class="container-maquinas">

            <h1 class="title-section">Máquinas existentes:</h1>

            <form method="GET" class="filtro-maquinas">

                <input type="text" name="busca" value="<?= htmlspecialchars($busca) ?>" placeholder="Pesquisar...">

                <select name="categoria" onchange="this.form.submit()">
                    <option value="">Todas categorias</option>
                    <option value="terraplanagem">Terraplanagem</option>
                    <option value="perfuracao">Perfuração</option>
                    <option value="movimentacao">Movimentação</option>
                    <option value="prensagem">Prensagem</option>
                    <option value="equipamentos-industriais">Equipamentos Industriais</option>
                </select>

                <button type="submit">Buscar</button>
            </form>

            <!-- ========================= -->
            <!-- MÁQUINAS -->
            <!-- ========================= -->
            <section class="maquinas-container">

                <?php foreach ($maquinas as $maq): ?>

                    <div class="maquina-card">

                        <h2><?= htmlspecialchars($maq['descricao_maquina']) ?></h2>

                        <img src="../../IMAGENS/TESTE (DASHBOARD CLIENT)/1.png">

                        <p>
                            Categoria:
                            <span>
                                <?= $categoriasLabel[$maq['categoria']] ?? ucfirst($maq['categoria']) ?>
                            </span>
                        </p>
                        <p>Horas: <?= $maq['horas_atuais'] ?>h</p>
                        <p>Valor: R$ <?= number_format($maq['valor_diaria'], 2, ',', '.') ?></p>

                        <div class="status <?= $maq['status'] ?>">
                            <?= $statusLabel[$maq['status']] ?? ucfirst($maq['status']) ?>
                        </div>

                        <a href="editar.php?id=<?= $maq['id_maquinas'] ?>">Editar</a>

                    </div>

                <?php endforeach; ?>

            </section>

            <!-- ========================= -->
            <!-- PAGINAÇÃO SIMPLES -->
            <!-- ========================= -->
            <div style="margin-top:20px; display:flex; gap:8px; flex-wrap:wrap;">

                <?php for ($i = 1; $i <= $totalPaginas; $i++): ?>

                    <a href="?pagina=<?= $i ?>&busca=<?= urlencode($busca) ?>&categoria=<?= urlencode($categoria) ?>">
                        <?= $i ?>
                    </a>

                <?php endfor; ?>

            </div>
        </div>

    </main>

</body>

</html>