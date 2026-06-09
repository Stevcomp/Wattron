<?php
session_start();

// PRIORIDADE 1: POST
$idOrcamento = isset($_POST['id_orcamento'])
    ? intval($_POST['id_orcamento'])
    : (isset($_SESSION['id_orcamento']) ? $_SESSION['id_orcamento'] : 0);

$valorNome = $_POST['nome_projeto']
    ?? ($_SESSION['nome_projeto'] ?? '');

$valorTotalFinal = $_POST['total']
    ?? ($_SESSION['total_pagamento'] ?? 0);

// validação segura
if ($idOrcamento === 0 || empty($valorNome)) {
    header("Location: formOrcamento.php");
    exit;
}
?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Wattron - Formas de Pagamento</title>
</head>

<body>

<div class="container-pagamento">

    <h2>Escolha a Forma de Pagamento</h2>
    <p>Selecione uma das opções abaixo para realizar a locação.</p>

    <p><strong>Nome do projeto:</strong> <?= htmlspecialchars($valorNome) ?></p>
    <p><strong>Valor Total a Pagar:</strong> R$ <?= number_format($valorTotalFinal, 2, ',', '.') ?></p>

    <form method="POST" action="processarPagamento.php">

        <input type="hidden" name="id_orcamento" value="<?= $idOrcamento ?>">
        <input type="hidden" name="nome_projeto" value="<?= htmlspecialchars($valorNome) ?>">
        <input type="hidden" name="total_geral" value="<?= $valorTotalFinal ?>">

        <div class="opcoes-grupo">

            <div class="cartao-opcao">
                <h3>🟢 PIX</h3>
                <p>Aprovação imediata.</p>
                <button type="submit" name="metodo_pagamento" value="pix" formaction="pagamento.php">
                    Pagar com PIX
                </button>
            </div>

            <br>

            <div class="cartao-opcao">
                <h3>💳 Cartão</h3>
                <p>Parcelamento disponível.</p>
                <button type="submit" name="metodo_pagamento" value="credito" formaction="pagamento.php">
                    Pagar com Crédito
                </button>
            </div>

            <br>

            <div class="cartao-opcao">
                <h3>📄 Boleto</h3>
                <p>Compensação em até 3 dias úteis.</p>
                <button type="submit" name="metodo_pagamento" value="boleto" formaction="pagamento.php">
                    Gerar Boleto
                </button>
            </div>

        </div>

    </form>

    <div class="bloco-voltar">
        <br><br>
        <a href="formOrcamento.php">Voltar ao Início</a>
    </div>

</div>

</body>
</html>