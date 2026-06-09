<?php

session_start();

require_once 'conexao.php';

if (!isset($_SESSION['id_cliente'])) {
    header("Location: cadastroCliente.php");
    exit;
}

$categorias = [
    'terraplanagem' => 'Terraplanagem',
    'perfuracao' => 'Perfuração',
    'movimentacao' => 'Movimentação',
    'prensagem' => 'Prensagem',
    'equipamentos-industriais' => 'Equipamentos Industriais'
];

?>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <title>Wattron - Escolher Máquinas</title>
</head>

<body>

<h2>Solicitar Orçamento de Equipamentos</h2>
<h3>Selecione as máquinas desejadas</h3>

<form action="detalhesOrcamento.php" method="POST">

<?php

$selecionados = $_POST['selecionados'] ?? [];

foreach ($categorias as $categoriaBanco => $categoriaNome) {

    echo "<hr>";
    echo "<h3>$categoriaNome</h3>";

    $stmt = $pdo->prepare("
        SELECT *
        FROM equipamentos
        WHERE categoria = ?
        ORDER BY descricao_maquina
    ");
    //AQUI NAO FOI ADICIONADO O CRUD POR CONTA QUE NO CRUD NÃO EXISTE A FUNÇÃO DE ORDER BY, ENT DECIDIMOS DEIXARMOS A CONSULTA ASSIM MESMO

    $stmt->execute([$categoriaBanco]);

    while ($equipamento = $stmt->fetch()) {

        $checked = in_array(
            $equipamento['id_maquinas'],
            $selecionados
        ) ? 'checked' : '';

        ?>

        <div>

            <input
                type="checkbox"
                name="selecionados[]"
                value="<?= $equipamento['id_maquinas'] ?>"
                id="maq<?= $equipamento['id_maquinas'] ?>"
                <?= $checked ?>
            >

            <label for="maq<?= $equipamento['id_maquinas'] ?>">

                <?= htmlspecialchars($equipamento['descricao_maquina']) ?>

                -
                <?= htmlspecialchars($equipamento['marca']) ?>

                -
                <?= htmlspecialchars($equipamento['modelo']) ?>

                (R$ <?= number_format($equipamento['valor_diaria'],2,',','.') ?>/dia)

            </label>

        </div>

        <?php
    }
}

?>

<br>

<button type="submit">
    Avançar
</button>

</form>

</body>

</html>