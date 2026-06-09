<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/homepage.css">
</head>

<body>
    <header>
        <a class="container-logotipo" href="index.php">
            <img class="logo-img" src="../../IMAGENS/logo-ofc.png">
            <img class="logotipo-img" src="../../IMAGENS/logotipo.png">
        </a>

        <div class="menu-direita">

            <ul>
                <li class="menu-item">
                    <a href="./sobre-nos.html">
                        <p>Sobre Nós</p>
                    </a>
                </li>
            </ul>

            <ul>
                <li class="menu-item">
                    <a href="./contato.html">
                        <p>Contato</p>
                    </a>
                </li>
            </ul>

            <!-- DROPDOWN MÁQUINAS -->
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

            <ul>
                <li class="menu-item dropdown <?php if ($abrirDropdown) {
                    echo 'active';
                } ?>">

                    <!-- SE ESTIVER FECHADO -->
                    <?php if ($abrirDropdown == false) { ?>

                        <a href="?dropdown=true" class="menu-svg">
                            <p>Máquinas</p>
                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 -960 960 960" class="svg-maquinas">
                                <path d="M480-360 280-560h400L480-360Z" />
                            </svg>
                        </a>

                    <?php } ?>



                    <!-- SE ESTIVER ABERTO -->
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
                            <a href="./maquinas.php" class="title-coluna">Terraplanagem</a>

                            <p>Escavadeira Hidráulica</p>
                            <p>Trator de Esteira</p>
                            <p>Motoniveladora</p>
                            <p>Pá Carregadeira</p>
                            <p>Rolo Compactador</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="./maquinas.php" class="title-coluna">Perfuração</a>
                            <p>Perfuratriz Hidráulica</p>
                            <p>Perfurador de Solo</p>
                            <p>Martelete Industrial</p>
                            <p>Perfuratriz Pneumática</p>
                            <p>Sonda Rotativa</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="./maquinas.php" class="title-coluna">Movimentação</a>
                            <p>Empilhadeira</p>
                            <p>Guindaste</p>
                            <p>Plataforma Elevatória</p>
                            <p>Manipulador Telescópico</p>
                            <p>Transpaleteira Elétrica</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="./maquinas.php" class="title-coluna">Prensagem</a>
                            <p>Prensa Hidráulica</p>
                            <p>Prensa Mecânica</p>
                            <p>Compactadora Industrial</p>
                            <p>Pré-Prensa Industrial</p>
                            <p>Prensa Enfardadeira</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="./maquinas.php" class="title-coluna">Equipamentos Industriais</a>
                            <p>Gerador Industrial</p>
                            <p>Compressor de Ar</p>
                            <p>Soldadora Industrial</p>
                            <p>Bomba Industrial</p>
                            <p>Torre de Iluminação</p>
                        </div>

                    </div>
                </li>
            </ul>

            <a href="./login.html" class="botao-login">Login</a>

        </div>
    </header>

    <section class="conteudo-inicial">

        <div class="imagens-background">
            <img class="img-esquerda" src="../../IMAGENS/img-esquerda.png">
            <img class="img-direita" src="../../IMAGENS/img-direita.png">
        </div>

        <div class="texto-slogan">
            <p>Força que mantém</p>
            <p><strong>sua</strong> obra em movimento.</p>
        </div>

        <div class="texto-introducao">
            <p>Há mais de <strong>10 anos</strong> na industria, oferecendo
                as melhores máquinas da industria para sua construção.</p>
        </div>
    </section>

    <section class="conteudo-meio">

        <div class="redirecinar-sites">
            <div class="texto-card">
                <p>Equipamentos que mantêm sua operação em movimento.</p>
            </div>

            <div class="card-container">

                <a class="card-item" href="./maquinas.php">
                    <img src="../../IMAGENS/terraplanagem.png" class="img-card">
                    <p class="info-card">Terraplenagem</p>
                </a>
                <a class="card-item" href="./maquinas.php">
                    <img src="../../IMAGENS/perfuracao.png" class="img-card">
                    <p class="info-card">Perfuração</p>
                </a>
                <a class="card-item" href="./maquinas.php">
                    <img src="../../IMAGENS/movimentacao.png" class="img-card">
                    <p class="info-card">Movimentação</p>
                </a>
                <a class="card-item" href="./maquinas.php">
                    <img src="../../IMAGENS/prensagem.png" class="img-card">
                    <p class="info-card">Prensagem</p>
                </a>
                <a class="card-item" href="./maquinas.php">
                    <img src="../../IMAGENS/equipamentos-industriais.png" class="img-card">
                    <p class="info-card">Equipamentos Industriais</p>
                </a>
            </div>
        </div>

        <div class="container-numeros">

            <div class="texto-porque">
                <img class="imglogotipo-porque" src="../../IMAGENS/logotipo.png">
                <p>em <strong>números</strong></p>
            </div>

            <div class="grid-container-numeros">
                <div class="card-numero">
                    <h2 class="numero">+ 10</h2>
                    <p>Anos no mercado</p>
                </div>

                <div class="card-numero">
                    <h2 class="numero">+ 500</h2>
                    <p>Clientes atendidos</p>
                </div>

                <div class="card-numero">
                    <h2 class="numero"">+ 120</h2>
                <p>Máquinas disponíveis</p>
            </div>

            <div class=" card-numero">
                        <h2 class="numero">24</h2>
                        <p>Horas de suporte técnico</p>
                </div>
            </div>
        </div>

        <div class="container-porque">

            <div class="texto-card">
                <p>Porque utilizar nossos equipamentos?</p>
            </div>

            <div class="container-cards-porque">

                <div class="card-porque">
                    <input type="checkbox" id="card1">

                    <label class="topo-card-porque" for="card1">
                        <div class="info-card">
                            <span class="material-symbols-outlined">
                                precision_manufacturing
                            </span>
                            <h3>Equipamentos Modernos</h3>
                        </div>
                        <span class="icone-dropdown">+</span>
                    </label>

                    <div class="dropdown-porque">
                        <p>Trabalhamos com máquinas modernas e revisadas para garantir
                            desempenho, eficiência e segurança em cada operação.</p>
                        <p>Equipamentos preparados para atender diferentes demandas
                            com máxima produtividade.</p>
                    </div>
                </div>

                <div class="card-porque">
                    <input type="checkbox" id="card2">

                    <label class="topo-card-porque" for="card2">
                        <div class="info-card">
                            <span class="material-symbols-outlined">
                                build
                            </span>
                            <h3>Manutenção Garantida</h3>
                        </div>
                        <span class="icone-dropdown">+</span>
                    </label>

                    <div class="dropdown-porque">
                        <p>Todos os equipamentos passam por inspeções e manutenção preventiva frequente, reduzindo
                            falhas e aumentando a confiabilidade.</p>
                        <p>Isso garante maior disponibilidade das máquinas e menos tempo parado na sua
                            obra ou serviço.</p>
                    </div>
                </div>

                <div class="card-porque">
                    <input type="checkbox" id="card3">

                    <label class="topo-card-porque" for="card3">
                        <div class="info-card">
                            <span class="material-symbols-outlined">
                                support_agent
                            </span>
                            <h3>Atendimento Ágil</h3>
                        </div>
                        <span class="icone-dropdown">+</span>
                    </label>

                    <div class="dropdown-porque">
                        <p>Nossa equipe está preparada para oferecer suporte rápido e
                            eficiente sempre que sua operação precisar.</p>
                        <p>Priorizamos um atendimento próximo para solucionar dúvidas
                            e necessidades com rapidez.</p>
                    </div>
                </div>

                <div class="card-porque">
                    <input type="checkbox" id="card4">

                    <label class="topo-card-porque" for="card4">
                        <div class="info-card">
                            <span class="material-symbols-outlined">
                                monitoring
                            </span>
                            <h3>Mais Economia</h3>
                        </div>
                        <span class="icone-dropdown">+</span>
                    </label>

                    <div class="dropdown-porque">
                        <p>Alugue equipamentos de alta performance sem custos elevados
                            de compra e manutenção, otimizando seus investimentos.</p>
                        <p>Uma solução prática para reduzir despesas e manter sua
                            operação sempre ativa.</p>
                    </div>
                </div>
            </div>
        </div>

        <div class="CTA">
            <p class="texto-cta">Precisando de equipamentos para sua operação?</p>
            <a href="#" class="botao-cta">Contate-nos</a>
        </div>

    </section>

    <footer class="footer">

        <div class="footer-gradient"></div>

        <div class="footer-conteudo">

            <div class="footer-logo">
                <img src="../../IMAGENS/logotipo.png">
            </div>

            <div class="footer-links">
                <a href="./sobre-nos.html">Sobre Nós</a>
                <a href="./maquinas.php">Máquinas</a>
                <a href="./contato.html">Contato</a>
                <a href="./login.html">Login</a>
            </div>

            <div class="footer-copy">
                <p>© 2026 Wattron - Todos os direitos reservados.</p>
            </div>

        </div>

    </footer>
</body>