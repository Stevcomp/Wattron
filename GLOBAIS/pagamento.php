<?php
require_once 'conexao.php';
require_once 'crud.php';

if ($_SERVER['REQUEST_METHOD'] != 'POST') {
    header("Location: formOrcamento.php");
    exit;
}

$idOrcamento = isset($_POST['id_orcamento']) ? intval($_POST['id_orcamento']) : 0;
$valorNome = isset($_POST['nome_projeto']) ? $_POST['nome_projeto'] : '';
$valorTotalFinal = isset($_POST['total_geral']) ? floatval($_POST['total_geral']) : 0.00;
$metodoPagamento = isset($_POST['metodo_pagamento']) ? $_POST['metodo_pagamento'] : '';
?>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Wattron - Tela de Pagamento</title>
    </head>
<body>

<div class="">
    <h2>Wattron - Processamento de Pagamento</h2>
    <p>Nome do Projeto: <strong><?php echo htmlspecialchars($valorNome); ?></strong></p>
    <p>Valor: <strong>R$ <?php echo number_format($valorTotalFinal, 2, ',', '.'); ?></strong></p>
    <hr>
</div>

<div class="">

    <?php if ($metodoPagamento === 'pix'): ?>
        <div class="bloco-pix">
            <h3>🟢 Pagamento via PIX</h3>
            <p>Escaneie o QR Code abaixo com o aplicativo do seu banco:</p>

            <div class="">
                QR CODE
            </div>

            <p>Ou copie o código Copia e Cola:</p>
            <textarea class="" readonly>wattron-pix-pagamento-simulado-id-<?php echo $idOrcamento; ?>-total-<?php echo $valorTotalFinal; ?></textarea>
            
            <form method="POST" action="processarPagamento.php">
                <input type="hidden" name="id_orcamento" value="<?php echo $idOrcamento; ?>">
                <input type="hidden" name="nome_projeto" value="<?php echo htmlspecialchars($valorNome); ?>">
                <input type="hidden" name="total_geral" value="<?php echo $valorTotalFinal; ?>">
                <br>
                <button type="submit" name="btn_confirmar_pagamento" class="btn-sucesso">Já efetuam o pagamento no App</button>
            </form>
        </div>

    <?php elseif ($metodoPagamento === 'credito'): ?>
        <div class="">
            <h3>💳 Pagamento via Cartão de Crédito ou Débito</h3>
            
            <form method="POST" action="processarPagamento.php">
                <input type="hidden" name="id_orcamento" value="<?php echo $idOrcamento; ?>">
                <input type="hidden" name="nome_projeto" value="<?php echo htmlspecialchars($valorNome); ?>">
                <input type="hidden" name="total_geral" value="<?php echo $valorTotalFinal; ?>">

                <div class="">
                    <label>Número do Cartão: </label>
                    <input type="text" placeholder="0000 0000 0000 0000" required>
                </div><br>
                
                <div class="">
                    <label>Nome impresso no Cartão: </label>
                    <input type="text" placeholder="Ex: JOAO S SILVA" required>
                </div><br>
                
                <div class="">
                    <label>Validade: </label>
                    <input type="text" placeholder="MM/AA" required> 
                    <label>CVV: </label>
                    <input type="text" placeholder="123" required>
                </div><br>

                <div class="">
                    <label>Parcelas: </label>
                    <select required>
                        <option value="1">1x de R$ <?php echo number_format($valorTotalFinal, 2, ',', '.'); ?> sem juros</option>
                        <?php
                        for ($i = 2; $i <= 12; $i++) {
                            $valorParcela = $valorTotalFinal / $i;
                            echo "<option value='{$i}'>{$i}x de R$ " . number_format($valorParcela, 2, ',', '.') . " com juros de 0,99%</option>";
                        }
                        ?>
                    </select>
                </div><br>

                <button type="submit" name="btn_confirmar_pagamento" class="btn-sucesso">Pagar com Cartão</button>
            </form>
        </div>

    <?php elseif ($metodoPagamento === 'boleto'): ?>
        <div class="">
            <h3>📄 Boleto Bancário Gerado</h3>
            <p>Seu boleto foi gerado com sucesso. Use a linha digitável abaixo no seu internet banking:</p>
            <p class="">
                34191.79001 01043.513184 91020.150008 7 90000<?php echo str_pad($idOrcamento, 5, "0", STR_PAD_LEFT); ?>
            </p>

            <button type="button" class="btn-pdf" onclick="alert('Simulação de download do PDF')">Imprimir / Baixar Boleto em PDF</button>
            
            <form method="POST" action="processarPagamento.php">
                <input type="hidden" name="id_orcamento" value="<?php echo $idOrcamento; ?>">
                <input type="hidden" name="nome_projeto" value="<?php echo htmlspecialchars($valorNome); ?>">
                <input type="hidden" name="total_geral" value="<?php echo $valorTotalFinal; ?>">
                <br>
                <button type="submit" name="btn_confirmar_pagamento" class="btn-sucesso">Concluir e voltar ao início</button>
            </form>
        </div>

    <?php else: ?>
        <div class="">
            <p>Método de pagamento inválido.</p>
        </div>
    <?php endif; ?>

</div>

<div class="">
    <br><br>
    <form method="POST" action="formasDP.php">
        <input type="hidden" name="id_orcamento" value="<?php echo $idOrcamento; ?>">
        <input type="hidden" name="nome_projeto" value="<?php echo htmlspecialchars($valorNome); ?>">
        <input type="hidden" name="total_geral" value="<?php echo $valorTotalFinal; ?>">
        
        <button type="submit">
            Voltar para escolha de pagamento
        </button>
    </form>
</div>

</body>
</html>