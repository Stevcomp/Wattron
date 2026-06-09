<?php
session_start();
require_once 'conexao.php';

if (!isset($_SESSION['id_cliente'])) {
    header("Location: cadastroCliente.php");
    exit;
}

if (
    !isset($_POST['selecionados']) ||
    !is_array($_POST['selecionados']) ||
    empty($_POST['selecionados'])
) {
    die("<h2>Erro: Selecione pelo menos uma máquina</h2>");
}

$idsSelecionados = array_map('intval', $_POST['selecionados']);

$placeholders = implode(',', array_fill(0, count($idsSelecionados), '?'));

$stmt = $pdo->prepare("
    SELECT id_maquinas, descricao_maquina, modelo, marca, valor_diaria, quantidade
    FROM equipamentos
    WHERE id_maquinas IN ($placeholders)
");

//AQUI NAO FOI ADICIONADO A FUNÇÃO DO CRUD POR CONTA QUE ELE NÃO SUPORTA CONSULTAS COM VÁRIOS PARÂMETROS DINÂMICOS (IN (?)), ENTAO DECIDIMOS DEIXAR ASSIM

$stmt->execute($idsSelecionados);
$equipamentos = $stmt->fetchAll(PDO::FETCH_ASSOC);
?>

<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Detalhes Orçamento</title>
</head>

<body>

<h2>Configure seu Orçamento</h2>

<form action="logicaOrcamento.php" method="POST">

    <label>Nome do Projeto:</label>
    <input type="text" name="nome_projeto" required>

    <h3>Equipamentos</h3>

    <?php foreach ($equipamentos as $eq): ?>

        <input type="hidden" name="selecionados[]" value="<?= $eq['id_maquinas'] ?>">

        <p><strong><?= htmlspecialchars($eq['descricao_maquina']) ?></strong></p>

        <input type="hidden" name="valor<?= $eq['id_maquinas'] ?>" value="<?= $eq['valor_diaria'] ?>">

        <label>Quantidade:</label>
        <input type="number"
               name="quantidade<?= $eq['id_maquinas'] ?>"
               min="1"
               max="<?= $eq['quantidade'] ?>"
               value="1"
               required>

        <hr>

    <?php endforeach; ?>

    <h3>Local</h3>

    <input type="text" name="estado" required placeholder="Estado">
    <input type="text" name="cidade" required placeholder="Cidade">
    <input type="text" name="bairro" required placeholder="Bairro">
    <input type="text" name="endereco" required placeholder="Endereço">
    <input type="text" name="cep" required placeholder="CEP">

    <h3>Distância</h3>
    <input type="number" step="0.1" name="distancia_km" required>

    <h3>Tempo</h3>
    <input type="number" name="tempo" value="1" required>

    <select name="periodo">
        <option value="dia">Dias</option>
        <option value="mes">Meses</option>
    </select>

    <br><br>

    <button type="submit">Calcular Orçamento</button>

</form>

</body>
</html>