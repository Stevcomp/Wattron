<?php
session_start();
require_once 'conexao.php';
require_once 'crud.php';

/* =========================
   VALIDAÇÃO DE LOGIN
========================= */
if (!isset($_SESSION['id_cliente'])) {
    die("Cliente não logado.");
}

$idCliente = $_SESSION['id_cliente'];

/* =========================
   DADOS RECEBIDOS
========================= */
$idOrcamento = intval($_POST['id_orcamento'] ?? 0);
$idPagamento = intval($_POST['id_pagamento'] ?? 0);
$metodo = $_POST['metodo_pagamento'] ?? 'pix';

/* =========================
   VALIDAÇÕES
========================= */
if (!$idOrcamento) {
    header("Location: formOrcamento.php");
    exit;
}

if (!$idPagamento) {
    die("Pagamento não encontrado.");
}

/* =========================
   1. ATUALIZA PAGAMENTO (PRIORIDADE)
========================= */
update(
    $pdo,
    'pagamentos',
    [
        'status' => 'pago',
        'metodo' => $metodo,
        'data_pagamento' => date('Y-m-d H:i:s')
    ],
    'id_pagamento = ?',
    [$idPagamento]
);

/* =========================
   2. ATUALIZA ORÇAMENTO
========================= */
update(
    $pdo,
    'orcamento',
    ['status' => 'aprovado'],
    'id_orcamento = ?',
    [$idOrcamento]
);

/* =========================
   3. BUSCA ORÇAMENTO
========================= */
$orcamento = read(
    $pdo,
    'orcamento',
    'id_orcamento = ?',
    [$idOrcamento]
);

if (!$orcamento) {
    die("Orçamento não encontrado");
}

/* =========================
   4. BUSCA CLIENTE
========================= */
$cliente = read(
    $pdo,
    'clientes',
    'id_cliente = ?',
    [$idCliente]
);

/* =========================
   5. BUSCA CONTRATO (MAIS RECENTE)
========================= */
$contratos = readAll(
    $pdo,
    'contratos',
    'id_cliente = ?',
    [$idCliente]
);

$contrato = $contratos ? $contratos[count($contratos) - 1] : null;

?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <title>Pagamento Confirmado</title>
</head>

<body>

    <h1>Pagamento realizado com sucesso!</h1>

    <p><strong>Orçamento:</strong> #<?= $idOrcamento ?></p>

    <p><strong>Projeto:</strong>
        <?= htmlspecialchars($orcamento['nome_projeto']) ?>
    </p>

    <p><strong>Método de pagamento:</strong>
        <?= htmlspecialchars($metodo) ?>
    </p>

    <hr>

    <h2>Seu acesso ao sistema</h2>

    <p><strong>Login (Email):</strong>
        <?= htmlspecialchars($cliente['email']) ?>
    </p>

    <p><strong>Senha:</strong>
        <?= htmlspecialchars($cliente['senha']) ?>
    </p>

    <hr>

    <h2>Dados do contrato</h2>

    <p><strong>Contrato:</strong>
        <?= htmlspecialchars($contrato['nome_contrato'] ?? 'N/A') ?>
    </p>

    <p><strong>Status:</strong>
        <?= htmlspecialchars($contrato['status'] ?? 'N/A') ?>
    </p>

    <br>

    <a href="login.php">Ir para login</a>

</body>

</html>