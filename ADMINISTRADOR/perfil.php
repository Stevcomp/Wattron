<?php
session_start();
require_once "../GLOBAIS/conexao.php";



/* =========================
   PROTEÇÃO DE ACESSO
========================= */
if (!isset($_SESSION['tipo'])) {
    header("Location: ../GLOBAIS/login.php");
    exit;
}

$usuario = [];
$total_contratos = 0;

/* =========================
   ADMIN
========================= */
if ($_SESSION['tipo'] == 'admin') {

    $usuario = [
        'nome' => $_SESSION['nome'],
        'email' => 'admin@wattron.com',
        'telefone' => '—',
        'cpf' => '—',
        'tipo' => 'Administrador'
    ];

    $total_contratos = $pdo->query("SELECT COUNT(*) FROM contratos")->fetchColumn();
}

/* =========================
   CLIENTE
========================= */

if ($_SESSION['tipo'] == 'cliente') {

    $id = $_SESSION['id_cliente'];

    $stmt = $pdo->prepare("
        SELECT *
        FROM clientes
        WHERE id_cliente = :id
        LIMIT 1
    ");

    $stmt->execute([':id' => $id]);
    $c = $stmt->fetch();

    if (!$c) {
        die("Usuário não encontrado.");
    }

    $usuario = [
        'nome' => $c['nome_cliente'],
        'email' => $c['email'],
        'telefone' => $c['telefone'],
        'cpf' => !empty($c['cpf']) ? $c['cpf'] : $c['cnpj'],
        'tipo' => ucfirst($c['tipo_usuario']),
    ];

    $stmt2 = $pdo->prepare("
        SELECT COUNT(*) 
        FROM contratos 
        WHERE id_cliente = :id
    ");
    $stmt2->execute([':id' => $id]);
    $total_contratos = $stmt2->fetchColumn();
}
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/ADMINISTRADOR/perfil.css">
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

        <section class="container-principal">

            <h1 class="title-contratos">Meu perfil:</h1>

            <div class="informacoes-perfil">

                <div class="informacoes-esquerda">

                    <p><strong>Nome:</strong> <?= htmlspecialchars($usuario['nome']) ?></p>

                    <p><strong>Email:</strong> <?= htmlspecialchars($usuario['email']) ?></p>

                    <p><strong>Telefone:</strong> <?= htmlspecialchars($usuario['telefone']) ?></p>

                    <div class="container-senha">
                        <p><strong>Senha:</strong> ********</p>
                        <a href="#" class="botao-alterar-senha">Alterar senha</a>
                    </div>

                    <p><strong>CPF/CNPJ:</strong> <?= htmlspecialchars($usuario['cpf']) ?></p>

                    <p><strong>Tipo de usuário:</strong> <?= $usuario['tipo'] ?></p>

                    <p><strong>Total de contratos:</strong> <?= $total_contratos ?></p>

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

</html>