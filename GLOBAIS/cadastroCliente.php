<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Cadastro Cliente</title>
</head>
<body>

<h2>Cadastro de Cliente</h2>

<form action="criarCliente.php" method="POST">

    <label>Nome:</label>
    <input type="text" name="nome_cliente" required>
    <br><br>

    <label>CPF:</label>
    <input type="text" name="cpf">
    <br><br>

    <label>CNPJ:</label>
    <input type="text" name="cnpj">
    <br><br>

    <label>Email:</label>
    <input type="email" name="email" required>
    <br><br>

    <label>Telefone:</label>
    <input type="text" name="telefone" required>
    <br><br>

    <label>Senha:</label>
    <input type="password" name="senha" required>
    <br><br>

    <button type="submit">
        Continuar para Orçamento
    </button>

</form>

</body>
</html>