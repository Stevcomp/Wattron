<?php
session_start();
require_once 'conexao.php';
require_once 'crud.php';

if (!isset($_SESSION['id_cliente'])) {
    die("Cliente não identificado.");
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header("Location: formOrcamento.php");
    exit;
}

$idCliente = $_SESSION['id_cliente'];

$nomeProjeto = $_POST['nome_projeto'] ?? '';
$tempo = intval($_POST['tempo'] ?? 1);
$periodo = $_POST['periodo'] ?? 'dia';
$distanciaKm = floatval($_POST['distancia_km'] ?? 0);
$totalFinal = floatval($_POST['total'] ?? 0);

$multiplicador = ($periodo === 'mes') ? 30 : 1;
$dias = $tempo * $multiplicador;

$valorFrete = $distanciaKm * 6.75;

try {

    /* =========================
       1. ORÇAMENTO
    ========================= */
    $idOrcamento = create($pdo, 'orcamento', [
        'id_cliente' => $idCliente,
        'nome_projeto' => $nomeProjeto,
        'tempo_valor' => $tempo,
        'tempo_unidade' => $periodo,
        'distancia_km' => $distanciaKm,
        'valor_frete' => $valorFrete,
        'total_geral' => $totalFinal,
        'status' => 'pendente'
    ]);

    /* =========================
       2. CONTRATO (ÚNICO - FIXO AQUI)
    ========================= */
    $inicio = date('Y-m-d');
    $fim = date('Y-m-d', strtotime("+$dias days"));

    // 🔥 CORREÇÃO CRÍTICA: evita duplicate entry no nome_contrato
    $nomeContrato = "CTR-$idOrcamento-" . uniqid();

    $idContrato = create($pdo, 'contratos', [
        'id_cliente' => $idCliente,
        'nome_contrato' => $nomeContrato,
        'status' => 'ativo',
        'data_inicio' => $inicio,
        'data_vencimento' => $fim
    ]);

    /* =========================
   3. PAGAMENTO (CRIADO COMO PENDENTE)
========================= */

    $idPagamento = create($pdo, 'pagamentos', [
        'id_cliente' => $idCliente,
        'id_orcamento' => $idOrcamento,
        'metodo' => 'pix', // padrão inicial
        'valor' => $totalFinal,
        'status' => 'pendente'
    ]);

    /* =========================
       3. LOCAÇÕES + ITENS
    ========================= */
    foreach ($_POST['selecionados'] as $id) {

        $qtd = intval($_POST['quantidade' . $id] ?? 1);

        $stmt = $pdo->prepare("
            SELECT descricao_maquina, valor_diaria, quantidade
            FROM equipamentos
            WHERE id_maquinas = ?
        ");

        $stmt->execute([$id]);
        $eq = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$eq)
            continue;

        if ($eq['quantidade'] < $qtd) {
            die("Estoque insuficiente: " . $eq['descricao_maquina']);
        }

        // ITEM ORÇAMENTO
        create($pdo, 'orcamento_equipamento', [
            'id_orcamento' => $idOrcamento,
            'id_maquina' => $id,
            'quantidade' => $qtd
        ]);



        // LOCAÇÃO
        create($pdo, 'locacoes', [
            'id_cliente' => $idCliente,
            'id_maquinas' => $id,
            'data_retirada' => $inicio,
            'tempo_locacao' => $dias,
            'data_limite' => $fim,
            'status' => 'ativa'
        ]);

        // 🔥 ATUALIZA STATUS DA MÁQUINA
        update(
            $pdo,
            'equipamentos',
            ['status' => 'alugada'],
            'id_maquinas = ?',
            [$id]
        );
    }

    /* =========================
       SESSION PARA PAGAMENTO
    ========================= */
    $_SESSION['id_orcamento'] = $idOrcamento;
    $_SESSION['id_contrato'] = $idContrato;
    $_SESSION['nome_projeto'] = $nomeProjeto;
    $_SESSION['total_pagamento'] = $totalFinal;

} catch (PDOException $e) {
    die("Erro: " . $e->getMessage());
}
?>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Sucesso</title>
</head>

<body>

    <h2>Orçamento criado com sucesso!</h2>

    <p>Total: R$ <?= number_format($totalFinal, 2, ',', '.') ?></p>

    <form method="POST" action="formasDP.php">

        <input type="hidden" name="id_orcamento" value="<?= $idOrcamento ?>">
        <input type="hidden" name="id_contrato" value="<?= $idContrato ?>">
        <input type="hidden" name="total" value="<?= $totalFinal ?>">

        <button type="submit">Ir para pagamento</button>

    </form>

</body>

</html>