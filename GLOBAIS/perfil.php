<?php
session_start();
require("../LOGICA/crud.php");


$idCliente = $_SESSION['id_cliente'] ?? null;

if (!$idCliente) {
    die("Usuário não logado.");
}

// usuario 
$stmt = $pdo->prepare("
    SELECT id_cliente, nome_cliente, email, telefone, cpf
    FROM clientes
    WHERE id_cliente = ?
    LIMIT 1
");

$stmt->execute([$idCliente]);
$usuario = $stmt->fetch(PDO::FETCH_ASSOC);

// total dos contratos que o nosso cliente tem

$stmt = $pdo->prepare("
    SELECT COUNT(*) AS total
    FROM contratos
    WHERE id_cliente = ?
");

$stmt->execute([$idCliente]);
$totalContratos = $stmt->fetch(PDO::FETCH_ASSOC);
?>

<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/CLIENTE/perfil.css">
</head>

<body>

<nav>
    <a class="logo-redirecionar" href="../GLOBAIS/homepage.php">
        <img src="../../IMAGENS/logo-ofc.png" class="imglogo-nav">
        <img src="../../IMAGENS/logotipo.png" class="imglogotipo-nav">
    </a>

    <ul class="nav-itens">
        <li><a href="./dashboard.php" class="nav-item">
            <span class="material-symbols-outlined">format_list_bulleted</span>
            <p>Painel Geral</p>
        </a></li>

        <li><a href="./contratos.php" class="nav-item">
            <span class="material-symbols-outlined">article</span>
            <p>Contratos</p>
        </a></li>

        <li><a href="./suporte.php" class="nav-item">
            <span class="material-symbols-outlined">support_agent</span>
            <p>Suporte</p>
        </a></li>

        <li><a href="./perfil.php" class="nav-item">
            <span class="material-symbols-outlined">account_circle</span>
            <p>Perfil</p>
        </a></li>

        <li><a href="../GLOBAIS/logout.php" class="nav-item">
            <span class="material-symbols-outlined">logout</span>
            <p>Sair</p>
        </a></li>
    </ul>
</nav>

<main>

<section class="container-principal">

    <h1 class="title-contratos">Meu perfil:</h1>

    <div class="informacoes-perfil">

        <div class="informacoes-esquerda">

            <p><strong>Nome:</strong> <?= htmlspecialchars($usuario['nome_cliente']) ?></p>
            <p><strong>Email:</strong> <?= htmlspecialchars($usuario['email']) ?></p>
            <p><strong>Telefone:</strong> <?= htmlspecialchars($usuario['telefone']) ?></p>

            <div class="container-senha">
                <p><strong>Senha:</strong> ********</p>
                <a href="#" class="botao-alterar-senha">Alterar senha</a>
            </div>

            <p><strong>CPF:</strong> <?= htmlspecialchars($usuario['cpf']) ?></p>

            <p>
                <strong>Total de contratos assinados:</strong>
                <?= $totalContratos['total'] ?>
            </p>

        </div>

        <div class="informacoes-direita">

            <div class="container-imagem">
                <img src="../../IMAGENS/perfil-icon.png">
                <p><strong>Imagem:</strong> perfil-icon.png</p>
            </div>

            <a href="#" class="botao">Editar perfil</a>
        </div>

    </div>

</section>

</main>

</body>