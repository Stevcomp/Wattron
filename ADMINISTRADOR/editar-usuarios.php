<?php
session_start();
require_once "../GLOBAIS/conexao.php";

/* =========================
   PEGAR ID DO USUÁRIO
========================= */
if (!isset($_GET['id'])) {
    die("ID do usuário não informado.");
}

$id = (int) $_GET['id'];

/* =========================
   BUSCAR USUÁRIO
========================= */
$stmt = $pdo->prepare("SELECT * FROM clientes WHERE id_cliente = :id LIMIT 1");
$stmt->execute([':id' => $id]);
$usuario = $stmt->fetch();

if (!$usuario) {
    die("Usuário não encontrado.");
}

/* =========================
   UPDATE (SALVAR ALTERAÇÕES)
========================= */
if ($_SERVER['REQUEST_METHOD'] === 'POST') {

    $dados = [
        'nome_cliente' => $_POST['nome_cliente'],
        'email' => $_POST['email'],
        'telefone' => $_POST['telefone'],
        'cpf' => $_POST['cpf'],
        'cnpj' => $_POST['cnpj'],
        'tipo_usuario' => $_POST['tipo_usuario'],
        'status' => $_POST['status'],
        'senha' => $_POST['senha']
    ];

    $sql = "
        UPDATE clientes 
        SET 
            nome_cliente = :nome_cliente,
            email = :email,
            telefone = :telefone,
            cpf = :cpf,
            cnpj = :cnpj,
            tipo_usuario = :tipo_usuario,
            status = :status,
            senha = :senha
        WHERE id_cliente = :id
    ";

    $stmt = $pdo->prepare($sql);

    $stmt->execute([
        ':nome_cliente' => $dados['nome_cliente'],
        ':email' => $dados['email'],
        ':telefone' => $dados['telefone'],
        ':cpf' => $dados['cpf'],
        ':cnpj' => $dados['cnpj'],
        ':tipo_usuario' => $dados['tipo_usuario'],
        ':status' => $dados['status'],
        ':senha' => $dados['senha'],
        ':id' => $id
    ]);

    header("Location: usuarios.php");
    exit();
}
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">

    <title>Editar Usuário | Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/DETALHES/editar-usuarios.css">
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

        <form method="POST">

            <div class="grid">
                <section class="container-geral">

                    <div class="title-container">
                        <h1>Editar Usuário:</h1>
                        <p>#<?= $usuario['id_cliente'] ?></p>
                    </div>

                    <div class="grid-containergeral">

                        <!-- PERFIL -->
                        <div class="container-card">

                            <div class="info-usuario-geral">

                                <img src="../../IMAGENS/perfil-icon.png">

                                <div class="dados-usuario-geral">

                                    <input type="text" name="nome_cliente"
                                        value="<?= htmlspecialchars($usuario['nome_cliente']) ?>">

                                    <input type="text" name="cargo" value="Cliente">

                                    <input type="text" name="empresa" value="Wattron">

                                    <select name="status">
                                        <option value="ativo" <?= $usuario['status'] == 'ativo' ? 'selected' : '' ?>>Ativo
                                        </option>
                                        <option value="inativo" <?= $usuario['status'] == 'inativo' ? 'selected' : '' ?>>
                                            Inativo</option>
                                    </select>

                                </div>

                            </div>

                        </div>

                        <!-- DETALHES -->
                        <div class="container-card">

                            <div class="info-usuario-detalhes">

                                <div class="dados-usuario-detalhes">

                                    <div class="grupo-detalhes">

                                        <h2>Contato</h2>

                                        <ul>

                                            <li>
                                                <input type="email" name="email"
                                                    value="<?= htmlspecialchars($usuario['email']) ?>">
                                            </li>

                                            <li>
                                                <input type="text" name="telefone"
                                                    value="<?= htmlspecialchars($usuario['telefone']) ?>">
                                            </li>

                                            <li>
                                                <input type="text" name="cpf"
                                                    value="<?= htmlspecialchars($usuario['cpf']) ?>">
                                            </li>

                                            <li>
                                                <input type="text" name="cnpj"
                                                    value="<?= htmlspecialchars($usuario['cnpj']) ?>">
                                            </li>

                                        </ul>

                                    </div>

                                    <div class="grupo-detalhes">

                                        <h2>Conta</h2>

                                        <ul>

                                            <li>
                                                <select name="tipo_usuario">
                                                    <option value="cliente"
                                                        <?= $usuario['tipo_usuario'] == 'cliente' ? 'selected' : '' ?>>Cliente
                                                    </option>
                                                    <option value="administrador"
                                                        <?= $usuario['tipo_usuario'] == 'administrador' ? 'selected' : '' ?>>
                                                        Administrador</option>
                                                </select>
                                            </li>

                                            <li>
                                                <input type="password" name="senha"
                                                    value="<?= htmlspecialchars($usuario['senha']) ?>">
                                            </li>

                                        </ul>

                                    </div>

                                </div>

                            </div>

                        </div>

                    </div>

                    <!-- BOTÕES -->
                    <div class="acoes-usuario-geral">

                        <button type="submit" class="botao-usuario-geral">
                            Salvar Alterações
                        </button>

                        <a href="usuarios.php" class="botao-usuario-geral">
                            Cancelar
                        </a>

                    </div>

                </section>
            </div>

        </form>

    </main>

</body>

</html>