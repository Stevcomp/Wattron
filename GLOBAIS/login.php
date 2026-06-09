<?php
session_start();
require_once 'conexao.php';

if ($_SERVER['REQUEST_METHOD'] == 'POST') {

    $email = trim($_POST['email']);
    $senha = trim($_POST['senha']);

    // LOGIN DO ADMINISTRADOR
    if ($email == 'admin@wattron.com' && $senha == 'admin123') {

        $_SESSION['tipo'] = 'admin';
        $_SESSION['nome'] = 'Administrador';

        header("Location: ../ADMINISTRADOR/dashboard.php");
        exit();
    }

    // LOGIN DO CLIENTE
    $stmt = $pdo->prepare("
        SELECT *
        FROM clientes
        WHERE email = :email
        LIMIT 1
    ");

    $stmt->execute([
        ':email' => $email
    ]);

    $cliente = $stmt->fetch();

    if (!$cliente) {
        die("E-mail não encontrado.");
    }

    if ($senha != $cliente['senha']) {
        die("Senha incorreta.");
    }

    $_SESSION['tipo'] = 'cliente';
    $_SESSION['id_cliente'] = $cliente['id_cliente'];
    $_SESSION['nome_cliente'] = $cliente['nome_cliente'];
    $_SESSION['email'] = $cliente['email'];

    header("Location: ../CLIENTE/dashboard.php");
    exit();
}
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/login.css">
</head>

<body>

    <section class="conteudo">

        <img src="../../IMAGENS/img-login.png" class="img-background">

        <div class="container-login">
            <div class="titulo-login">
                <h1>LOGIN</h1>
                <img src="../../IMAGENS/logotipo.png" class="img-login">
            </div>
            <form class="formulario" method="POST">
                <div class="login-input">
                    <p>Digite aqui seu usuário:</p>
                    <input type="text" name="email">
                </div>

                <div class="login-input">
                    <p>Digite aqui sua senha:</p>
                    <input type="password" name="senha">
                </div>
                <div class="login-button">
                    <button type="reset"><b>Limpar</b></button>
                    <button type="submit"><b>Enviar</b></button>
                </div>
            </form>
        </div>
    </section>
</body>

</html>