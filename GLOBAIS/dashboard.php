<?php
session_start();
require("../LOGICA/crud.php");



$idCliente = $_SESSION['id_cliente'] ?? null;

if (!$idCliente) {
    die("Usuário não logado.");
}



$stmt = $pdo->prepare("
SELECT
    e.descricao_maquina,
    e.imagem,
    e.horas_totais,
    e.horas_atuais
FROM locacoes l
INNER JOIN equipamentos e
ON e.id_maquinas = l.id_maquinas
WHERE l.id_cliente = ?
AND l.data_devolucao IS NULL
ORDER BY (e.horas_totais - e.horas_atuais) ASC
LIMIT 4
");

$stmt->execute([$idCliente]);
$locacoes = $stmt->fetchAll(PDO::FETCH_ASSOC);



$stmt = $pdo->prepare("
SELECT *
FROM contratos
WHERE id_cliente = ?
ORDER BY id_contrato DESC
LIMIT 5
");

$stmt->execute([$idCliente]);
$contratos = $stmt->fetchAll(PDO::FETCH_ASSOC);



$stmt = $pdo->prepare("
SELECT *
FROM pagamentos
WHERE id_cliente = ?
ORDER BY id_pagamento DESC
LIMIT 5
");

$stmt->execute([$idCliente]);
$pagamentos = $stmt->fetchAll(PDO::FETCH_ASSOC);



$stmt = $pdo->prepare("
SELECT DISTINCT
    e.descricao_maquina,
    e.imagem,
    e.horas_manutencao,
    e.horas_atuais
FROM equipamentos e
INNER JOIN locacoes l
ON l.id_maquinas = e.id_maquinas
WHERE l.id_cliente = ?
AND (e.horas_manutencao - e.horas_atuais) <= 20
LIMIT 4
");

$stmt->execute([$idCliente]);
$manutencoes = $stmt->fetchAll(PDO::FETCH_ASSOC);

?>

<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/CLIENTE/dashboard.css">
</head>

<body>

    <nav>
        <a class="logo-redirecionar" href="../GLOBAIS/homepage.php">
            <img src="../../IMAGENS/logo-ofc.png" class="imglogo-nav">
            <img src="../../IMAGENS/logotipo.png" class="imglogotipo-nav">
        </a>
        <ul class="nav-itens">

            <li><a href="./dashboard.php" class="nav-item">
                    <span class="material-symbols-outlined">
                        format_list_bulleted
                    </span>
                    <p class="text-nav-item">Painel Geral</p>
                </a></li>

            <li><a href="./contratos.php" class="nav-item">
                    <span class="material-symbols-outlined">
                        article
                    </span>
                    <p class="text-nav-item">Contratos</p>
                </a></li>

            <li><a href="./suporte.php" class="nav-item">
                    <span class="material-symbols-outlined">
                        support_agent
                    </span>
                    <p class="text-nav-item">Suporte</p>
                </a></li>

            <li><a href="./perfil.php" class="nav-item">
                    <span class="material-symbols-outlined">
                        account_circle
                    </span>
                    <p class="text-nav-item">Perfil</p>
                </a></li>

            <li><a href="login.php" class="nav-item">
                    <span class="material-symbols-outlined">
                        logout
                    </span>
                    <p class="text-nav-item">Sair</p>
                </a></li>

        </ul>
    </nav>

    <main>

        <section class="container-maquinas-horas">

        <h1 class="title-maquinas-horas">Minhas locações:</h1>

<?php if (count($locacoes) == 0): ?>
    <div class="container-total-maquinas-manutencao nao">
        <span class="material-symbols-outlined">check_circle</span>
        <p class="text-total-maquinas-manutencao">Nenhuma locação vigente</p>
    </div>
<?php endif; ?>

            <div class="grid-cards-maquinas-horas">

<?php if(count($locacoes) > 0): ?>

    <?php foreach($locacoes as $locacao): ?>

        <?php
            $restante =
            $locacao['horas_totais']
            -
            $locacao['horas_atuais'];

            $alerta = $restante <= 20;
        ?>

        <div class="card-maquinas-horas">

            <p>
                <?= htmlspecialchars($locacao['descricao_maquina']) ?>
            </p>

            <img
                src="../../UPLOADS/<?= htmlspecialchars($locacao['imagem']) ?>"
                class="img-maquinas-horas"
            >

            <p class="info-maquina-horas">
                Horas restantes alocadas:
            </p>

            <div class="container-fracao-maquina-horas">

                <div class="variavel-maquina-horas">

                    <?php if($alerta): ?>

                        <span class="material-symbols-outlined texto-vermelho aviso-maquinas-horas">
                            priority_high
                        </span>

                    <?php endif; ?>

                    <p class="fracao-maquina-horas <?= $alerta ? 'texto-vermelho' : '' ?>">
                        <?= $restante ?>
                    </p>

                    <p class="barra-fracao-maquina-horas">/</p>

                    <p class="fracao-maquina-horas">
                        <?= $locacao['horas_totais'] ?>
                    </p>

                </div>

                <p class="fracao-maquina-horas">
                    <strong>HORAS</strong>
                </p>

            </div>

        </div>

    <?php endforeach; ?>

<?php else: ?>

    <div class="container-total-maquinas-manutencao nao">

        <span class="material-symbols-outlined">
            check_circle
        </span>

        <p class="text-total-maquinas-manutencao">
            Nenhuma locação vigente
        </p>

    </div>

<?php endif; ?>



</section>

        <section class="grid-containeres-dashboard">

            <section class="container-dashboard">

                <h1 class="title-contratos">Meus contratos:</h1>

                <div class="aviso">
                    <!-- SE NÃO TIVER CONTRATOS, MOSTRAR:-->
                    <div class="container-total-maquinas-manutencao nao">
                        <span class="material-symbols-outlined">
                            check_circle
                        </span>
                        <p class="text-total-maquinas-manutencao">Nenhum contrato vigente</p>
                    </div>
                </div>

                <table>

                    <thead>
                        <tr>
                            <th>Nome do Contrato</th>
                            <th>Status</th>
                            <th>Detalhes</th>
                        </tr>
                    </thead>

                    <tbody>

<?php foreach($contratos as $contrato): ?>

<?php
$statusClass = strtolower(str_replace(' ', '-', $contrato['status']));
?>

<tr>
    <td><?= htmlspecialchars($contrato['nome_contrato']) ?></td>

    <td>
        <span class="status <?= $statusClass ?>">
            <?= htmlspecialchars(ucfirst($contrato['status'])) ?>
        </span>
    </td>

    <td>
        <a href="contrato.php?id=<?= (int)$contrato['id_contrato'] ?>">
            <span class="material-symbols-outlined">open_in_new</span>
        </a>
    </td>
</tr>

<?php endforeach; ?>

</tbody>
                </table>

            </section>

            <section class="container-dashboard">

                <h1 class="title-pagamentos">Meus pagamentos:</h1>

                <div class="aviso">
                    <!-- SE NÃO TIVER PAGAMENTOS, MOSTRAR:-->
                    <div class="container-total-maquinas-manutencao nao">
                        <span class="material-symbols-outlined">
                            check_circle
                        </span>
                        <p class="text-total-maquinas-manutencao">Nenhum pagamento vigente</p>
                    </div>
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
<?php foreach($pagamentos as $pagamento): ?>

<?php
$status = $pagamento['status'];

$classe = 'ativo';
$icone = 'paid';

if ($status === 'pendente') {
    $classe = 'alerta-status';
    $icone = 'schedule';
}

if ($status === 'atrasado') {
    $classe = 'manutencao';
    $icone = 'error';
}
?>

<tr>
    <td><?= htmlspecialchars($pagamento['nome_pagamento']) ?></td>

    <td>
        <span class="status <?= $classe ?>">
            <?= htmlspecialchars(ucfirst($status)) ?>
            <span class="material-symbols-outlined"><?= $icone ?></span>
        </span>
    </td>

    <td>
        <a href="pagamento.php?id=<?= (int)$pagamento['id_pagamento'] ?>">
            <span class="material-symbols-outlined">open_in_new</span>
        </a>
    </td>
</tr>

<?php endforeach; ?>

</tbody>

                </table>

            </section>

        </section>

        <section class="container-manutencoes">

    <h1 class="title-maquinas-horas">Minhas manutenções:</h1>

    <div class="aviso-manutencao">

        <?php if (count($manutencoes) > 0): ?>

            <div class="container-total-maquinas-manutencao sim">
                <span class="material-symbols-outlined">warning</span>
                <p>
                    <?= count($manutencoes) ?> máquinas próximas da manutenção
                </p>
            </div>

        <?php else: ?>

            <div class="container-total-maquinas-manutencao nao">
                <span class="material-symbols-outlined">check_circle</span>
                <p>Nenhuma máquina próxima da manutenção</p>
            </div>

        <?php endif; ?>

    </div>

    <div class="container-cards-maquinas-horas">
        <div class="grid-cards-maquinas-horas">

            <?php foreach($manutencoes as $maquina): ?>

                <?php
                    $restante =
                    $maquina['horas_manutencao']
                    - $maquina['horas_atuais'];
                ?>

                <div class="card-maquinas-horas">

                    <p><?= htmlspecialchars($maquina['descricao_maquina']) ?></p>

                    <img
                        src="../../UPLOADS/<?= htmlspecialchars($maquina['imagem']) ?>"
                        class="img-maquinas-horas"
                    >

                    <p class="info-maquina-horas">
                        Horas para manutenção:
                    </p>

                    <div class="container-fracao-maquina-horas">

                        <div class="variavel-maquina-horas">

                            <p class="fracao-maquina-horas texto-vermelho">
                                <?= $restante ?>
                            </p>

                            <p class="barra-fracao-maquina-horas">/</p>

                            <p class="fracao-maquina-horas">
                                <?= $maquina['horas_manutencao'] ?>
                            </p>

                        </div>

                        <p class="fracao-maquina-horas"><strong>HORAS</strong></p>

                    </div>

                </div>

            <?php endforeach; ?>

        </div>
    </div>

</section>
    </main>
</body>