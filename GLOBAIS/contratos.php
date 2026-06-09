<?php

require("../LOGICA/crud.php");
session_start();
/*
    validação para ver se o cliente está logado no site do projeto
*/
if(!isset($_SESSION['id_cliente'])){

    header("Location: login.php");
    exit();

}

$id_cliente = $_SESSION['id_cliente'];

$sql = "
    SELECT *
    FROM contratos
    WHERE id_cliente = :id_cliente
    ORDER BY data_vencimento ASC
";

$stmt = $pdo->prepare($sql);
$stmt->bindValue(':id_cliente', $id_cliente);
$stmt->execute();

$contratos = $stmt->fetchAll(PDO::FETCH_ASSOC);

?>

<!DOCTYPE html>
<html lang="pt-br">

<head>

    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/CLIENTE/contratos.css">

</head>

<body>

<nav>

    <a class="logo-redirecionar" href="../GLOBAIS/homepage.php">
        <img src="../../IMAGENS/logo-ofc.png" class="imglogo-nav">
        <img src="../../IMAGENS/logotipo.png" class="imglogotipo-nav">
    </a>

    <ul class="nav-itens">

        <li>
            <a href="./dashboard.php" class="nav-item">

                <span class="material-symbols-outlined">
                    format_list_bulleted
                </span>

                <p class="text-nav-item">
                    Painel Geral
                </p>

            </a>
        </li>

        <li>
            <a href="./contratos.php" class="nav-item">

                <span class="material-symbols-outlined">
                    article
                </span>

                <p class="text-nav-item">
                    Contratos
                </p>

            </a>
        </li>

        <li>
            <a href="./suporte.php" class="nav-item">

                <span class="material-symbols-outlined">
                    support_agent
                </span>

                <p class="text-nav-item">
                    Suporte
                </p>

            </a>
        </li>

        <li>
            <a href="./perfil.php" class="nav-item">

                <span class="material-symbols-outlined">
                    account_circle
                </span>

                <p class="text-nav-item">
                    Perfil
                </p>

            </a>
        </li>

        <li>
            <a href="../LOGIN/logout.php" class="nav-item">

                <span class="material-symbols-outlined">
                    logout
                </span>

                <p class="text-nav-item">
                    Sair
                </p>

            </a>
        </li>

    </ul>

</nav>

<main>

    <section class="container-principal">

        <h1 class="title-contratos">
            Meus contratos
        </h1>

        <?php if(count($contratos) == 0): ?>

            <div class="aviso">

                <p class="text-aviso">

                    Nenhum contrato vigente

                    <strong>
                        Quer aumentar a eficiência da sua empresa?
                    </strong>

                    <a href="../GLOBAIS/homepage.php" class="botao">
                        Contrate-nos
                    </a>

                </p>

            </div>

        <?php else: ?>

            <table>

                <thead>

                    <tr>
                        <th>Nome do Contrato</th>
                        <th>Status</th>
                        <th>Data de Início</th>
                        <th>Data de Vencimento</th>
                        <th>Detalhes</th>
                    </tr>

                </thead>

                <tbody>

                <?php foreach($contratos as $contrato): ?>

                    <?php

                    $classeStatus = '';

                    switch($contrato['status']){

                        case 'ativo':
                            $classeStatus = 'ativo';
                            break;

                        case 'atrasado':
                            $classeStatus = 'alerta-status';
                            break;

                        case 'manutencao':
                            $classeStatus = 'manutencao';
                            break;

                    }

                    ?>

                    <tr>

                        <td>

                            <span class="text-nomecontrato">

                                <?= htmlspecialchars($contrato['nome_contrato']) ?>

                            </span>

                        </td>

                        <td>

                            <span class="status <?= $classeStatus ?>">

                                <?= ucfirst($contrato['status']) ?>

                            </span>

                        </td>

                        <td>

                            <span class="text-datainicio">

                                <?= date('d/m/Y', strtotime($contrato['data_inicio'])) ?>

                            </span>

                        </td>

                        <td>

                            <span class="text-datafim">

                                <?= date('d/m/Y', strtotime($contrato['data_vencimento'])) ?>

                            </span>

                        </td>

                        <td>

                            <a
                                href="detalhes_contrato.php?id=<?= $contrato['id_contrato'] ?>"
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

        <?php endif; ?>

    </section>

</main>

</body>
</html>