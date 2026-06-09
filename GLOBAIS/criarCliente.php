<?php

session_start();

require_once 'conexao.php';
require_once 'crud.php';

$nome = trim($_POST['nome_cliente']);
$email = trim($_POST['email']);
$telefone = trim($_POST['telefone']);
$cpf = trim($_POST['cpf']);
$cnpj = trim($_POST['cnpj']);
$senha = trim($_POST['senha']);

if(empty($cpf) && empty($cnpj)){
    die("Informe CPF ou CNPJ");
}

$where = "email = ?";
$params = [$email];

if (!empty($cpf)) {
    $where .= " OR cpf = ?";
    $params[] = $cpf;
}

if (!empty($cnpj)) {
    $where .= " OR cnpj = ?";
    $params[] = $cnpj;
}

$clienteExistente = read($pdo, 'clientes', $where, $params);

if ($clienteExistente) {
    die("Cliente já cadastrado.");
}

$idCliente = create($pdo, 'clientes', [
    'nome_cliente' => $nome,
    'cpf' => $cpf ?: null,
    'cnpj' => $cnpj ?: null,
    'email' => $email,
    'telefone' => $telefone,
    'senha' => $senha
]);

$_SESSION['id_cliente'] = $idCliente;
$_SESSION['nome_cliente'] = $nome;

header("Location: formOrcamento.php");
exit;