<head>
    <meta charset="UTF-8">

    <title>Wattron</title>

    <link rel="stylesheet" href="../../CSS/GLOBAIS/reset.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/variaveis.css">
    <link rel="stylesheet" href="../../CSS/GLOBAIS/maquinas.css">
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
                    <a href="#">
                        <p>Sobre Nós</p>
                    </a>
                </li>
            </ul>

            <ul>
                <li class="menu-item">
                    <a href="#">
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
                            <a href="#" class="title-coluna">Terraplanagem</a>

                            <p>Escavadeira Hidráulica</p>
                            <p>Trator de Esteira</p>
                            <p>Motoniveladora</p>
                            <p>Pá Carregadeira</p>
                            <p>Rolo Compactador</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="#" class="title-coluna">Perfuração</a>
                            <p>Perfuratriz Hidráulica</p>
                            <p>Perfurador de Solo</p>
                            <p>Martelete Industrial</p>
                            <p>Perfuratriz Pneumática</p>
                            <p>Sonda Rotativa</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="#" class="title-coluna">Movimentação</a>
                            <p>Empilhadeira</p>
                            <p>Guindaste</p>
                            <p>Plataforma Elevatória</p>
                            <p>Manipulador Telescópico</p>
                            <p>Transpaleteira Elétrica</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="#" class="title-coluna">Prensagem</a>
                            <p>Prensa Hidráulica</p>
                            <p>Prensa Mecânica</p>
                            <p>Compactadora Industrial</p>
                            <p>Pré-Prensa Industrial</p>
                            <p>Prensa Enfardadeira</p>
                        </div>

                        <div class="dropdown-coluna">
                            <a href="#" class="title-coluna">Equipamentos Industriais</a>
                            <p>Gerador Industrial</p>
                            <p>Compressor de Ar</p>
                            <p>Soldadora Industrial</p>
                            <p>Bomba Industrial</p>
                            <p>Torre de Iluminação</p>
                        </div>

                    </div>
                </li>
            </ul>

            <a href="#" class="botao-login">Login</a>

        </div>
    </header>

    <section class="container-maquinas">

        <div class="card-container">

            <!-- QUANDO FOR POR EXEMPLO maquinas.php?categoria=terraplanagem ENTÃO A CLASS "card-ativo" TEM QUE FICAR NO TERRAPLANAGEM, ASSIM VALE SE FOR DE OUTRA CATEGORIA -->
            <a class="card-item card-ativo" href="#terraplanagem">
                <img src="../../IMAGENS/terraplanagem.png">
            </a>

            <a class="card-item" href="#perfuracao">
                <img src="../../IMAGENS/perfuracao.png">
            </a>

            <a class="card-item" href="#movimentacao">
                <img src="../../IMAGENS/movimentacao.png">
            </a>

            <a class="card-item" href="#prensagem">
                <img src="../../IMAGENS/prensagem.png">
            </a>

            <a class="card-item" href="#equipamentos-industriais">
                <img src="../../IMAGENS/equipamentos-industriais.png">
            </a>

        </div>

        <div class="barra-maquinas">
            <img src="../../IMAGENS/barra.png">
        </div>

        <div class="title-maquinas">
            <!-- TROCAR POR UMA DAS CATEGORIAS DE ACORDO COM O BANCO DE DADOS
            TERRAPLANAGEM, PERFURAÇÃO, MOVIMENTAÇÃO, PRENSAGEM OU EQUIPAMENTOS INDUSTRIAS -->
            <h1>Terraplanagem</h1>
            <!-- COLOCAR UMA PEQUENA DESCRIÇÃO, EXEMPLO: -->
            <p>Equipamentos robustos para nivelamento, escavação e preparação de terrenos, garantindo eficiência,
                segurança e alto desempenho em obras de qualquer porte.</p>
        </div>

        <div class="container-cards-maquinas-horas">
            <div class="pesquisa-filtro">
                    <p>Pesquisar por nome ou marca:</p>
                    <input type="text" class="input-filtro">
                    <a href="./adicionar.html" class="botao">
                        Pesquisar
                    </a>
                </div>
            <div class="grid-cards-maquinas-horas">

                <a class="card-maquinas-horas" href="#pc130-10m0">
                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">PC130-10M0</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/pc130-10m0.png" class="img-maquinas-horas">

                        <!-- TROCAR PELAS INFORMAÇÕES DE CADA MÁQUINA -->
                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Escavadeira Hidráulica Compacta</span>
                        <span><strong>Marca:</strong> <span class="marca">Komatsu</span></span>
                        <span><strong>Potência:</strong> 95 HP</span>
                        <span><strong>Peso:</strong> 13 Ton</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 2.340h</span>
                        <span><strong>Diária:</strong> R$ 1.200</span>
                    </div>


                </a>

                <a class="card-maquinas-horas" href="#pc200-10m0">
                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">PC200-10M0</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/pc200-10m0.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Escavadeira Hidráulica Média</span>
                        <span><strong>Marca:</strong> <span class="marca">Komatsu</span></span>
                        <span><strong>Potência:</strong> 95 HP</span>
                        <span><strong>Peso:</strong> 13 Ton</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 2.340h</span>
                        <span><strong>Diária:</strong> R$ 1.200</span>
                    </div>

                </a>

                <a class="card-maquinas-horas" href="#pc4000-6">

                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">PC4000-6</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/pc4000-6.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Escavadeira de Mineração</span>
                        <span><strong>Marca:</strong> <span class="marca">Komatsu</span></span>
                        <span><strong>Potência:</strong> 95 HP</span>
                        <span><strong>Peso:</strong> 13 Ton</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 2.340h</span>
                        <span><strong>Diária:</strong> R$ 1.200</span>
                    </div>

                </a >

                <a class="card-maquinas-horas" href="#pc8000-6">

                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">PC8000-6</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/pc8000-6.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Escavadeira Ultra Heavy Mining</span>
                        <span><strong>Marca:</strong> <span class="marca">Komatsu</span></span>
                        <span><strong>Potência:</strong> 95 HP</span>
                        <span><strong>Peso:</strong> 13 Ton</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 2.340h</span>
                        <span><strong>Diária:</strong> R$ 1.200</span>
                    </div>

                </a>

                <!-- PESSOAL DO BACK, SE AQUI TIVER MAIS QUE >>12<< CARDS ADICIONAR UMA LÓGICA BASIQUINHA PARA QUE
                 SÓ MOSTRE OS 12 PRIMEIROS! E SE TIVER MAIS QUE 12 APARECER UM BOTÃO DE PÁGINAS PARA PASSAR PARA A PROXIMA PAGINA E MOSTRAR OS PRODUTOS RESTANTES! -->

                <a class="card-maquinas-horas" href="#d6t">
                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">D6T</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/d6t.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Trator de Esteira</span>
                        <span><strong>Marca:</strong> <span class="marca">Caterpillar</span></span>
                        <span><strong>Potência:</strong> 215 HP</span>
                        <span><strong>Peso:</strong> 21 Ton</span>
                        <span><strong>Capacidade:</strong> Lâmina 5,7 m³</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 2.850h</span>
                        <span><strong>Diária:</strong> R$ 3.400</span>
                    </div>


                </a>

                <a class="card-maquinas-horas" href="#sd110b">

                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">SD110B</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/sd110b.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Rolo Compactador</span>
                        <span><strong>Marca:</strong> <span class="marca">Volvo</span></span>
                        <span><strong>Potência:</strong> 131 HP</span>
                        <span><strong>Peso:</strong> 11 Ton</span>
                        <span><strong>Capacidade:</strong> Compactação Pesada</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 1.920h</span>
                        <span><strong>Diária:</strong> R$ 2.150</span>
                    </div>

                </a>

                <a class="card-maquinas-horas" href="#670g">

                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">670G</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/670g.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Motoniveladora</span>
                        <span><strong>Marca:</strong> <span class="marca">John Deere</span></span>
                        <span><strong>Potência:</strong> 215 HP</span>
                        <span><strong>Peso:</strong> 19 Ton</span>
                        <span><strong>Capacidade:</strong> Lâmina 3,7 m</span>
                        <span><strong>Status:</strong> Locada</span>
                        <span><strong>Horas:</strong> 3.140h</span>
                        <span><strong>Diária:</strong> R$ 3.050</span>
                    </div>

                </a>

                <a class="card-maquinas-horas" href="#pc8000-6">

                    <!-- TROCAR PARA O NOME DA VARIAVEL DA MÁQUINA -->
                    <p class="nome-maquina">PC8000-6</p>

                    <!-- TROCAR PARA A IMAGEM DA MÁQUINA VARIAVEL -->
                    <img src="../../IMAGENS/pc8000-6.png" class="img-maquinas-horas">

                    <div class="info-maquina-horas">
                        <span><strong>Tipo:</strong> Pá Carregadeira</span>
                        <span><strong>Marca:</strong> <span class="marca">CASE</span></span>
                        <span><strong>Potência:</strong> 230 HP</span>
                        <span><strong>Peso:</strong> 18 Ton</span>
                        <span><strong>Capacidade:</strong> 3,4 m³</span>
                        <span><strong>Status:</strong> Disponível</span>
                        <span><strong>Horas:</strong> 2.430h</span>
                        <span><strong>Diária:</strong> R$ 2.980</span>
                    </div>

                </a>
            </div>
        </div>

    </section>
    <footer class="footer">

        <div class="footer-gradient"></div>

        <div class="footer-conteudo">

            <div class="footer-logo">
                <img src="../../IMAGENS/logotipo.png">
            </div>

            <div class="footer-links">
                <a href="#">Sobre Nós</a>
                <a href="#">Máquinas</a>
                <a href="#">Contato</a>
                <a href="#">Login</a>
            </div>

            <div class="footer-copy">
                <p>© 2026 Wattron - Todos os direitos reservados.</p>
            </div>

        </div>

    </footer>


</body>