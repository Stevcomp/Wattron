<?php
require("../LOGICA/crud.php");
session_start();

$_SESSION = [];

session_destroy();

header("Location: login.php");
exit();
?>