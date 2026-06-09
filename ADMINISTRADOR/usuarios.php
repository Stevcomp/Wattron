<?php
session_start();
require_once "../GLOBAIS/conexao.php";

/* =========================
   BUSCA
========================= */
$busca = isset($_GET['busca']) ? trim($_GET['busca']) : "";

/* =========================
   PAGINAÇÃO
========================= */
$itens_por_pagina = 10;
$pagina = isset($_GET['pagina']) ? (int) $_GET['pagina'] : 1;
if ($pagina < 1)
    $pagina = 1;

$offset = ($pagina - 1) * $itens_por_pagina;

/* =========================
   CLIENTES (COM BUSCA)
========================= */
$sql = "
    SELECT *
    FROM clientes
    WHERE 1=1
";

$params = [];

/* FILTRO DE BUSCA */
if (!empty($busca)) {
    $sql .= " AND (nome_cliente LIKE :busca OR email LIKE :busca)";
    $params[':busca'] = "%$busca%";
}

/* PAGINAÇÃO */
$sql .= " ORDER BY id_cliente DESC LIMIT :limit OFFSET :offset";

$stmt = $pdo->prepare($sql);

/* bind da busca se existir */
foreach ($params as $key => $value) {
    $stmt->bindValue($key, $value, PDO::PARAM_STR);
}

/* bind pagination */
$stmt->bindValue(':limit', $itens_por_pagina, PDO::PARAM_INT);
$stmt->bindValue(':offset', $offset, PDO::PARAM_INT);

$stmt->execute();

$clientes = $stmt->fetchAll();

/* =========================
   TOTAL PAGINAS (COM BUSCA)
========================= */
$sql_total = "SELECT COUNT(*) FROM clientes WHERE 1=1";

if (!empty($busca)) {
    $sql_total .= " AND (nome_cliente LIKE :busca)";
    $stmt_total = $pdo->prepare($sql_total);
    $stmt_total->bindValue(':busca', "%$busca%", PDO::PARAM_STR);
    $stmt_total->execute();
} else {
    $stmt_total = $pdo->query($sql_total);
}

$total = $stmt_total->fetchColumn();
$total_paginas = ceil($total / $itens_por_pagina);

/* =========================
   CARDS
========================= */
$total_clientes = $total;

$novos_mes = $pdo->query("
    SELECT COUNT(*) FROM clientes 
    WHERE MONTH(id_cliente) = MONTH(CURRENT_DATE())
")->fetchColumn();

$com_cpf = $pdo->query("
    SELECT COUNT(*) FROM clientes WHERE cpf IS NOT NULL AND cpf != ''
")->fetchColumn();

$com_cnpj = $pdo->query("
    SELECT COUNT(*) FROM clientes WHERE cnpj IS NOT NULL AND cnpj != ''
")->fetchColumn();
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/ADMINISTRADOR/usuarios.css">
</head>

<body>

    <!-- ================= NAV ================= -->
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

        <!-- ================= CARDS ================= -->
        <section class="container-maquinas-horas">

            <h1 class="title-contratos">Visão geral:</h1>

            <div class="cards-dashboard">

                <div class="card-visaogeral">
                    <h2><?= $total_clientes ?></h2>
                    <p>Clientes Cadastrados</p>
                </div>

                <div class="card-visaogeral">
                    <h2><?= $novos_mes ?></h2>
                    <p>Novos este Mês</p>
                </div>

                <div class="card-visaogeral">
                    <h2><?= $com_cpf ?></h2>
                    <p>Clientes PF (CPF)</p>
                </div>

                <div class="card-visaogeral">
                    <h2><?= $com_cnpj ?></h2>
                    <p>Clientes PJ (CNPJ)</p>
                </div>

            </div>
        </section>

        <!-- ================= TABELA ================= -->
        <section class="container-principal">

            <h1 class="title-contratos">Clientes existentes:</h1>

            <form method="GET" class="pesquisa-filtro">

                <p>Pesquisar por usuário:</p>

                <input type="text" name="busca" class="input-filtro" value="<?= htmlspecialchars($busca) ?>"
                    placeholder="Nome ou email">

                <button type="submit" class="botao">
                    Pesquisar
                </button>

            </form>

            <table>

                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nome</th>
                        <th>Email</th>
                        <th>CPF / CNPJ</th>
                        <th>Tipo</th>
                        <th>Status</th>
                        <th>Telefone</th>
                        <th>Ações</th>
                    </tr>
                </thead>

                <tbody>

                    <?php foreach ($clientes as $c): ?>

                        <tr>

                            <td>#<?= $c['id_cliente'] ?></td>

                            <td><?= htmlspecialchars($c['nome_cliente']) ?></td>

                            <td><?= htmlspecialchars($c['email']) ?></td>

                            <td>
                                <?php
                                if (!empty($c['cnpj'])) {
                                    echo htmlspecialchars($c['cnpj']);
                                } else {
                                    echo htmlspecialchars($c['cpf']);
                                }
                                ?>
                            </td>

                            <td>
                                <?php if ($c['tipo_usuario'] == 'administrador'): ?>

                                    <span class="status administrador">
                                        Administrador
                                    </span>

                                <?php else: ?>

                                    <span class="status cliente">
                                        Cliente
                                    </span>

                                <?php endif; ?>
                            </td>

                            <td><span class="status <?= $c['status'] ?>">
                                    <?= ucfirst($c['status']) ?>
                                </span></td>

                            <td><?= htmlspecialchars($c['telefone']) ?></td>

                            <td class="acoes">

                                <a href="detalhes-usuario.php?id=<?= $c['id_cliente'] ?>" class="botao-editar">
                                    Detalhes
                                </a>

                                <a href="desativar-usuario.php?id=<?= $c['id_cliente'] ?>" class="botao-apagar">
                                    Apagar
                                </a>

                            </td>

                        </tr>

                    <?php endforeach; ?>

                </tbody>
            </table>

            <!-- ================= PAGINAÇÃO ================= -->
            <div>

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