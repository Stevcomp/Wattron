<?php
session_start();
require_once 'conexao.php';
require_once 'crud.php';

if (!isset($_SESSION['id_cliente'])) {
    header("Location: cadastroCliente.php");
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header("Location: formOrcamento.php");
    exit;
}

$nomeProjeto = $_POST['nome_projeto'] ?? 'Sem nome';
$tempo = intval($_POST['tempo'] ?? 1);
$periodo = $_POST['periodo'] ?? 'dia';
$distanciaKm = floatval($_POST['distancia_km'] ?? 0);

$multiplicador = ($periodo === 'mes') ? 30 : 1;
$dias = $tempo * $multiplicador;

$valorFrete = $distanciaKm * 6.75;

$totalEquipamentos = 0;
$itensCalculados = [];

foreach ($_POST['selecionados'] as $id) {

    $qtd = intval($_POST['quantidade' . $id] ?? 1);

    $eq = read($pdo, 'equipamentos', 'id_maquinas = ?', [$id]);

    if (!$eq) continue;

    $subtotal = $eq['valor_diaria'] * $qtd * $dias;

    $totalEquipamentos += $subtotal;

    $itensCalculados[] = [
        'id_maquina' => $eq['id_maquinas'],
        'nome' => $eq['descricao_maquina'],
        'quantidade' => $qtd,
        'subtotal' => $subtotal
    ];
}

$totalFinal = $totalEquipamentos + $valorFrete;
?>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Resumo Orçamento</title>
</head>

<body>

    <h2>Resumo do Orçamento</h2>

    <p>Projeto: <?= htmlspecialchars($nomeProjeto) ?></p>

    <?php foreach ($itensCalculados as $item): ?>
        <p>
            <?= $item['nome'] ?> -
            <?= $item['quantidade'] ?>x -
            R$ <?= number_format($item['subtotal'], 2, ',', '.') ?>
        </p>
    <?php endforeach; ?>

    <p>Frete: R$ <?= number_format($valorFrete, 2, ',', '.') ?></p>
    <h3>Total: R$ <?= number_format($totalFinal, 2, ',', '.') ?></h3>

    <form method="POST" action="salvarOrcamento.php">

        <input type="hidden" name="nome_projeto" value="<?= htmlspecialchars($nomeProjeto) ?>">
        <input type="hidden" name="tempo" value="<?= $tempo ?>">
        <input type="hidden" name="periodo" value="<?= $periodo ?>">
        <input type="hidden" name="distancia_km" value="<?= $distanciaKm ?>">
        <input type="hidden" name="total" value="<?= $totalFinal ?>">

        <?php foreach ($itensCalculados as $item): ?>
            <input type="hidden" name="selecionados[]" value="<?= $item['id_maquina'] ?>">
            <input type="hidden" name="quantidade<?= $item['id_maquina'] ?>" value="<?= $item['quantidade'] ?>">
        <?php endforeach; ?>

        <button type="submit">Confirmar Orçamento</button>

    </form>

</body>

</html>