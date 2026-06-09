<?php
session_start();
require_once "../GLOBAIS/conexao.php";

/* =========================
   PROTEÇÃO
========================= */
if (!isset($_SESSION['tipo'])) {
    header("Location: ../GLOBAIS/login.php");
    exit;
}

/* =========================
   ID DO USUÁRIO
========================= */
$id = isset($_GET['id']) ? (int) $_GET['id'] : 0;

if ($id <= 0) {
    die("Usuário inválido.");
}

/* =========================
   USUÁRIO
========================= */
$stmt = $pdo->prepare("
    SELECT *
    FROM clientes
    WHERE id_cliente = :id
    LIMIT 1
");

$stmt->execute([':id' => $id]);
$usuario = $stmt->fetch();

if (!$usuario) {
    die("Usuário não encontrado.");
}

/* =========================
   TOTAL DE CONTRATOS
========================= */
$stmt = $pdo->prepare("
    SELECT COUNT(*) 
    FROM contratos
    WHERE id_cliente = :id
");

$stmt->execute([':id' => $id]);
$total_contratos = $stmt->fetchColumn();

/* =========================
   ÚLTIMO LOGIN (simulado)
========================= */
$ultimo_login = "Não registrado";

/* =========================
   LOCAÇÕES / MÁQUINAS
========================= */
$stmt = $pdo->prepare("
    SELECT 
        e.descricao_maquina,
        e.marca,
        e.modelo,
        l.status,
        l.tempo_locacao,
        l.data_limite,
        l.data_devolucao
    FROM locacoes l
    INNER JOIN equipamentos e ON e.id_maquinas = l.id_maquinas
    WHERE l.id_cliente = :id
    ORDER BY l.id_locacao DESC
");

$stmt->execute([':id' => $id]);
$maquinas = $stmt->fetchAll();

/* =========================
   LOGS SIMPLES (contratos recentes)
========================= */
$stmt = $pdo->prepare("
    SELECT nome_contrato, status
    FROM contratos
    WHERE id_cliente = :id
    ORDER BY id_contrato DESC
    LIMIT 5
");

$stmt->execute([':id' => $id]);
$logs = $stmt->fetchAll();
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/DETALHES/detalhes-usuarios.css">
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

        <!-- ================= USUÁRIO ================= -->
        <section class="container-geral">

            <div class="title-container">
                <h1>Detalhes do Usuário:</h1>
                <p>#<?= $usuario['id_cliente'] ?></p>
            </div>

            <div class="grid-containergeral">

                <!-- PERFIL -->
                <div class="container-card">

                    <div class="info-usuario-geral">

                        <img src="../../IMAGENS/perfil-icon.png">

                        <div class="dados-usuario-geral">

                            <p><?= htmlspecialchars($usuario['nome_cliente']) ?></p>

                            <p>
                                <?= ucfirst($usuario['tipo_usuario']) ?>
                            </p>

                            <p><strong>Contratos:</strong> <?= $total_contratos ?></p>

                            <?php if ($usuario['status'] === 'ativo'): ?>
                                <div class="status-usuario-geral ativo">
                                    <span class="material-symbols-outlined">check_circle</span>
                                    <p>Ativo</p>
                                </div>
                            <?php else: ?>
                                <div class="status-usuario-geral inativo">
                                    <span class="material-symbols-outlined">cancel</span>
                                    <p>Inativo</p>
                                </div>
                            <?php endif; ?>

                        </div>

                    </div>

                </div>

                <!-- DETALHES -->
                <div class="container-card">

                    <div class="info-usuario-detalhes">

                        <div class="grupo-detalhes">

                            <h2>Contato</h2>

                            <ul>
                                <li><strong>Email:</strong> <?= $usuario['email'] ?></li>
                                <li><strong>Telefone:</strong> <?= $usuario['telefone'] ?></li>
                                <li>
                                    <strong>Documento:</strong>
                                    <?= $usuario['cpf'] ?: $usuario['cnpj'] ?>
                                </li>
                            </ul>

                        </div>

                        <div class="grupo-detalhes">

                            <h2>Conta</h2>

                            <ul>
                                <li><strong>Tipo:</strong> <?= ucfirst($usuario['tipo_usuario']) ?></li>
                                <li><strong>Status:</strong> <?= ucfirst($usuario['status']) ?></li>
                                <li><strong>Último login:</strong> <?= $ultimo_login ?></li>
                            </ul>

                        </div>

                    </div>

                </div>

            </div>

        </section>

        <!-- ================= SEGURANÇA ================= -->
        <section class="container">

            <div class="title-container">
                <h1>Segurança:</h1>
            </div>

            <div class="dados-seguranca">

                <div class="grupo-seguranca">

                    <h2>Histórico</h2>

                    <ul>
                        <li>Usuário criou conta recentemente</li>
                        <li>Sem logs de acesso ainda</li>
                    </ul>

                </div>

                <div class="grupo-seguranca">

                    <h2>Logs recentes</h2>

                    <ul>
                        <?php if (count($logs) > 0): ?>
                            <?php foreach ($logs as $l): ?>
                                <li>
                                    Contrato <strong><?= $l['nome_contrato'] ?></strong>
                                    (<?= $l['status'] ?>)
                                </li>
                            <?php endforeach; ?>
                        <?php else: ?>
                            <li>Nenhum log encontrado</li>
                        <?php endif; ?>
                    </ul>

                </div>

            </div>

        </section>

        <!-- ================= MÁQUINAS ================= -->
        <section class="container">

            <div class="title-container">
                <h1>Máquinas Associadas:</h1>
            </div>

            <table>

                <thead>
                    <tr>
                        <th>Máquina</th>
                        <th>Status</th>
                        <th>Tempo</th>
                        <th>Data limite</th>
                    </tr>
                </thead>

                <tbody>

                    <?php if (count($maquinas) > 0): ?>

                        <?php foreach ($maquinas as $m): ?>

                            <tr>

                                <td>
                                    <?= $m['descricao_maquina'] . " " . $m['marca'] . " " . $m['modelo'] ?>
                                </td>

                                <td><?= ucfirst($m['status']) ?></td>

                                <td><?= $m['tempo_locacao'] ?> dias</td>

                                <td><?= $m['data_limite'] ?></td>

                            </tr>

                        <?php endforeach; ?>

                    <?php else: ?>

                        <tr>
                            <td colspan="4">Nenhuma máquina associada</td>
                        </tr>

                    <?php endif; ?>

                </tbody>

            </table>

        </section>
        <!-- ================= AÇÕES ================= -->
        <section class="acoes-usuario-geral">

            <a href="editar-usuarios.php?id=<?= $usuario['id_cliente'] ?>" class="botao-editar">
                Editar
            </a>

            <a href="desativar-usuario.php?id=<?= $usuario['id_cliente'] ?>" class="botao-desativar">
                Desativar
            </a>

        </section>

    </main>

</body>

</html>