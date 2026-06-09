<link rel="stylesheet" href="header.css">

<header>
    <a class="container-logotipo" href="index.php">
        <img class="logo-img" src="../../IMAGENS/logo-ofc.png" alt="Logo">
        <img class="logotipo-img" src="../../IMAGENS/logotipo.png" alt="Logotipo">
    </a>

    <div class="menu-direita">
        <ul>
            <li class="menu-item">
                <a href="./sobre.php">
                    <p>Sobre Nós</p>
                </a>
            </li>

            <li class="menu-item">
                <a href="#">
                    <p>Contato</p>
                </a>
            </li>

            <?php
            $abrirDropdown = false;

            /* ABRIR */
            if (isset($_GET['dropdown'])) {
                $abrirDropdown = true;
            }

            /* FECHAR */
            if (isset($_GET['fechar'])) {
                $abrirDropdown = false;
            }
            ?>

            <li class="menu-item dropdown <?php if ($abrirDropdown) { echo 'active'; } ?>">

                <?php if ($abrirDropdown == false) { ?>
                    <a href="?dropdown=true" class="menu-svg">
                        <p>Máquinas</p>
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 -960 960 960" class="svg-maquinas">
                            <path d="M480-360 280-560h400L480-360Z" />
                        </svg>
                    </a>
                <?php } ?>

                <?php if ($abrirDropdown == true) { ?>
                    <a href="?fechar=true" class="menu-svg">
                        <p>Máquinas</p>
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 -960 960 960" class="svg-maquinas">
                            <path d="M480-360 280-560h400L480-360Z" />
                        </svg>
                    </a>
                <?php } ?>

                <div class="dropdown-menu">
                    <div class="dropdown-coluna">
                        <a href="#" class="title-coluna">Terraplanagem</a>
                        <a href="#">Escavadeira Hidráulica</a>
                        <a href="#">Trator de Esteira</a>
                        <a href="#">Motoniveladora</a>
                        <a href="#">Pá Carregadeira</a>
                        <a href="#">Rolo Compactador</a>
                    </div>

                    <div class="dropdown-coluna">
                        <a href="#" class="title-coluna">Perfuração</a>
                        <a href="#">Perfuratriz Hidráulica</a>
                        <a href="#">Perfurador de Solo</a>
                        <a href="#">Martelete Industrial</a>
                        <a href="#">Perfuratriz Pneumática</a>
                        <a href="#">Sonda Rotativa</a>
                    </div>

                    <div class="dropdown-coluna">
                        <a href="#" class="title-coluna">Movimentação</a>
                        <a href="#">Empilhadeira</a>
                        <a href="#">Guindaste</a>
                        <a href="#">Plataforma Elevatória</a>
                        <a href="#">Manipulador Telescópico</a>
                        <a href="#">Transpaleteira Elétrica</a>
                    </div>

                    <div class="dropdown-coluna">
                        <a href="#" class="title-coluna">Prensagem</a>
                        <a href="#">Prensa Hidráulica</a>
                        <a href="#">Prensa Mecânica</a>
                        <a href="#">Compactadora Industrial</a>
                        <a href="#">Pré-Prensa Industrial</a>
                        <a href="#">Prensa Enfardadeira</a>
                    </div>

                    <div class="dropdown-coluna">
                        <a href="#" class="title-coluna">Equipamentos Industriais</a>
                        <a href="#">Gerador Industrial</a>
                        <a href="#">Compressor de Ar</a>
                        <a href="#">Soldadora Industrial</a>
                        <a href="#">Bomba Industrial</a>
                        <a href="#">Torre de Iluminação</a>
                    </div>
                </div>
            </li>
        </ul>

        <a href="./login.php" class="botao-login">Login</a>
    </div>
</header>