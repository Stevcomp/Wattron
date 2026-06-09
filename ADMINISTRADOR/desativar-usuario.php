<?php
session_start();
require_once "../GLOBAIS/conexao.php";
require_once "../GLOBAIS/crud.php";

if (!isset($_GET['id'])) {
    die("ID não informado");
}

$id = (int) $_GET['id'];

try {

    // 1. pegar orçamentos do cliente
    $orcamentos = readAll($pdo, "orcamento", "id_cliente = ?", [$id]);

    foreach ($orcamentos as $o) {

        // apagar filhos do orçamento
        delete($pdo, "orcamento_equipamento", "id_orcamento = ?", [$o['id_orcamento']]);

        // apagar orçamento
        delete($pdo, "orcamento", "id_orcamento = ?", [$o['id_orcamento']]);
    }

    // 2. apagar locações
    delete($pdo, "locacoes", "id_cliente = ?", [$id]);

    // 3. apagar contratos (precisa vir antes de clientes)
    delete($pdo, "contratos", "id_cliente = ?", [$id]);

    // 4. apagar cliente
    delete($pdo, "clientes", "id_cliente = ?", [$id]);

    header("Location: usuarios.php?msg=usuario_removido");
    exit;

} catch (Exception $e) {
    die("Erro ao deletar usuário: " . $e->getMessage());
}