CREATE DATABASE IF NOT EXISTS wattron
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE wattron;

CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    perfil ENUM('CLIENTE', 'ADMINISTRADOR') NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    INDEX idx_usuarios_perfil_ativo (perfil, ativo)
) ENGINE=InnoDB;

CREATE TABLE clientes (
    usuario_id BIGINT NOT NULL,
    documento VARCHAR(18) NULL,
    telefone VARCHAR(25) NULL,
    PRIMARY KEY (usuario_id),
    CONSTRAINT fk_clientes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE RESTRICT,
    CONSTRAINT uk_clientes_documento UNIQUE (documento)
) ENGINE=InnoDB;

CREATE TABLE enderecos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    apelido VARCHAR(60) NOT NULL,
    cep VARCHAR(9) NOT NULL,
    logradouro VARCHAR(160) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    complemento VARCHAR(100) NULL,
    bairro VARCHAR(100) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    estado CHAR(2) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_enderecos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(usuario_id) ON DELETE RESTRICT,
    INDEX idx_enderecos_cliente (cliente_id)
) ENGINE=InnoDB;

CREATE TABLE categorias (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(80) NOT NULL,
    slug VARCHAR(90) NOT NULL,
    descricao VARCHAR(500) NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nome UNIQUE (nome),
    CONSTRAINT uk_categorias_slug UNIQUE (slug)
) ENGINE=InnoDB;

CREATE TABLE equipamentos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    categoria_id BIGINT NOT NULL,
    nome VARCHAR(140) NOT NULL,
    marca VARCHAR(80) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    imagem_url VARCHAR(500) NULL,
    especificacoes_json JSON NULL,
    valor_diaria DECIMAL(12,2) NOT NULL,
    quantidade_total INT NOT NULL,
    versao BIGINT NOT NULL DEFAULT 0,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_equipamentos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE RESTRICT,
    CONSTRAINT ck_equipamentos_preco CHECK (valor_diaria >= 0),
    CONSTRAINT ck_equipamentos_quantidade CHECK (quantidade_total >= 0),
    INDEX idx_equipamentos_categoria_ativo (categoria_id, ativo),
    INDEX idx_equipamentos_nome (nome),
    INDEX idx_equipamentos_marca_modelo (marca, modelo)
) ENGINE=InnoDB;

CREATE TABLE orcamentos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero VARCHAR(30) NOT NULL,
    cliente_id BIGINT NOT NULL,
    endereco_id BIGINT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NOT NULL,
    dias_cobrados INT NOT NULL,
    distancia_km DECIMAL(10,2) NOT NULL DEFAULT 0,
    tarifa_frete_km DECIMAL(12,2) NOT NULL DEFAULT 6.75,
    valor_frete DECIMAL(12,2) NOT NULL DEFAULT 0,
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
    total DECIMAL(12,2) NOT NULL DEFAULT 0,
    status ENUM('PENDENTE','APROVADO','RECUSADO','CANCELADO','EXPIRADO','CONVERTIDO') NOT NULL DEFAULT 'PENDENTE',
    justificativa TEXT NULL,
    reserva_expira_em DATETIME NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_orcamentos_numero UNIQUE (numero),
    CONSTRAINT fk_orcamentos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(usuario_id) ON DELETE RESTRICT,
    CONSTRAINT fk_orcamentos_endereco FOREIGN KEY (endereco_id) REFERENCES enderecos(id) ON DELETE RESTRICT,
    CONSTRAINT ck_orcamentos_periodo CHECK (data_fim >= data_inicio AND dias_cobrados >= 1),
    INDEX idx_orcamentos_cliente_data (cliente_id, criado_em),
    INDEX idx_orcamentos_status_data (status, criado_em)
) ENGINE=InnoDB;

CREATE TABLE itens_orcamento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    orcamento_id BIGINT NOT NULL,
    equipamento_id BIGINT NOT NULL,
    nome_snapshot VARCHAR(140) NOT NULL,
    marca_snapshot VARCHAR(80) NOT NULL,
    modelo_snapshot VARCHAR(100) NOT NULL,
    quantidade INT NOT NULL,
    valor_diaria_snapshot DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_itens_orcamento_orcamento FOREIGN KEY (orcamento_id) REFERENCES orcamentos(id) ON DELETE RESTRICT,
    CONSTRAINT fk_itens_orcamento_equipamento FOREIGN KEY (equipamento_id) REFERENCES equipamentos(id) ON DELETE RESTRICT,
    CONSTRAINT ck_itens_orcamento_quantidade CHECK (quantidade > 0),
    INDEX idx_itens_orcamento_orcamento (orcamento_id),
    INDEX idx_itens_orcamento_equipamento (equipamento_id)
) ENGINE=InnoDB;

CREATE TABLE contratos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero VARCHAR(30) NOT NULL,
    orcamento_id BIGINT NOT NULL,
    status ENUM('AGENDADO','EM_ANDAMENTO','ATRASADO','ENCERRADO','CANCELADO') NOT NULL DEFAULT 'AGENDADO',
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    encerrado_em DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_contratos_numero UNIQUE (numero),
    CONSTRAINT uk_contratos_orcamento UNIQUE (orcamento_id),
    CONSTRAINT fk_contratos_orcamento FOREIGN KEY (orcamento_id) REFERENCES orcamentos(id) ON DELETE RESTRICT,
    INDEX idx_contratos_status (status)
) ENGINE=InnoDB;

CREATE TABLE locacoes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    contrato_id BIGINT NOT NULL,
    item_orcamento_id BIGINT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim_prevista DATE NOT NULL,
    data_devolucao DATE NULL,
    condicao_devolucao VARCHAR(30) NULL,
    observacoes_devolucao TEXT NULL,
    status ENUM('AGENDADA','EM_ANDAMENTO','ATRASADA','DEVOLUCAO_SOLICITADA','ENCERRADA','CANCELADA') NOT NULL DEFAULT 'AGENDADA',
    PRIMARY KEY (id),
    CONSTRAINT uk_locacoes_item UNIQUE (item_orcamento_id),
    CONSTRAINT fk_locacoes_contrato FOREIGN KEY (contrato_id) REFERENCES contratos(id) ON DELETE RESTRICT,
    CONSTRAINT fk_locacoes_item FOREIGN KEY (item_orcamento_id) REFERENCES itens_orcamento(id) ON DELETE RESTRICT,
    CONSTRAINT ck_locacoes_periodo CHECK (data_fim_prevista >= data_inicio),
    INDEX idx_locacoes_periodo_status (status, data_inicio, data_fim_prevista)
) ENGINE=InnoDB;

CREATE TABLE pagamentos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    contrato_id BIGINT NOT NULL,
    metodo ENUM('PIX_SIMULADO','CARTAO_SIMULADO') NOT NULL,
    valor DECIMAL(12,2) NOT NULL,
    status ENUM('PENDENTE','CONFIRMADO','FALHOU','ESTORNADO') NOT NULL DEFAULT 'PENDENTE',
    referencia VARCHAR(40) NOT NULL,
    confirmado_em DATETIME NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_pagamentos_referencia UNIQUE (referencia),
    CONSTRAINT fk_pagamentos_contrato FOREIGN KEY (contrato_id) REFERENCES contratos(id) ON DELETE RESTRICT,
    CONSTRAINT ck_pagamentos_valor CHECK (valor >= 0),
    INDEX idx_pagamentos_status_data (status, criado_em)
) ENGINE=InnoDB;

CREATE TABLE manutencoes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipamento_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    motivo VARCHAR(180) NOT NULL,
    observacoes TEXT NULL,
    inicio DATE NOT NULL,
    previsao_fim DATE NOT NULL,
    concluida_em DATE NULL,
    status ENUM('AGENDADA','EM_ANDAMENTO','CONCLUIDA','CANCELADA') NOT NULL DEFAULT 'AGENDADA',
    PRIMARY KEY (id),
    CONSTRAINT fk_manutencoes_equipamento FOREIGN KEY (equipamento_id) REFERENCES equipamentos(id) ON DELETE RESTRICT,
    CONSTRAINT ck_manutencoes_quantidade CHECK (quantidade > 0),
    CONSTRAINT ck_manutencoes_periodo CHECK (previsao_fim >= inicio),
    INDEX idx_manutencoes_equipamento_periodo (equipamento_id, inicio, previsao_fim, status)
) ENGINE=InnoDB;

CREATE TABLE chamados (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    equipamento_id BIGINT NULL,
    assunto VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,
    status ENUM('ABERTO','EM_ATENDIMENTO','RESPONDIDO','ENCERRADO') NOT NULL DEFAULT 'ABERTO',
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_chamados_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(usuario_id) ON DELETE RESTRICT,
    CONSTRAINT fk_chamados_equipamento FOREIGN KEY (equipamento_id) REFERENCES equipamentos(id) ON DELETE RESTRICT,
    INDEX idx_chamados_cliente_data (cliente_id, criado_em),
    INDEX idx_chamados_status (status)
) ENGINE=InnoDB;

CREATE TABLE respostas_chamado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    chamado_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    mensagem TEXT NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_respostas_chamado_chamado FOREIGN KEY (chamado_id) REFERENCES chamados(id) ON DELETE RESTRICT,
    CONSTRAINT fk_respostas_chamado_autor FOREIGN KEY (autor_id) REFERENCES usuarios(id) ON DELETE RESTRICT,
    INDEX idx_respostas_chamado_data (chamado_id, criado_em)
) ENGINE=InnoDB;

INSERT INTO categorias (nome, slug, descricao) VALUES
    ('Terraplanagem', 'terraplanagem', 'Máquinas para movimentação e preparação de solo.'),
    ('Perfuração', 'perfuracao', 'Equipamentos para perfuração industrial e de solo.'),
    ('Movimentação de cargas', 'movimentacao-de-cargas', 'Equipamentos para içamento e movimentação de cargas.'),
    ('Prensagem', 'prensagem', 'Prensas e equipamentos para conformação industrial.'),
    ('Equipamentos industriais', 'equipamentos-industriais', 'Equipamentos de apoio para operações industriais.')
ON DUPLICATE KEY UPDATE descricao = VALUES(descricao);

INSERT INTO equipamentos (categoria_id, nome, marca, modelo, descricao, valor_diaria, quantidade_total)
SELECT c.id, 'Escavadeira hidráulica', 'Demo Industrial', 'EX-200',
       'Equipamento demonstrativo para escavação e movimentação de solo.', 1250.00, 3
FROM categorias c WHERE c.slug = 'terraplanagem'
AND NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo = 'EX-200');

INSERT INTO equipamentos (categoria_id, nome, marca, modelo, descricao, valor_diaria, quantidade_total)
SELECT c.id, 'Perfuratriz industrial', 'Demo Industrial', 'PF-80',
       'Equipamento demonstrativo para perfuração em aplicações industriais.', 890.00, 2
FROM categorias c WHERE c.slug = 'perfuracao'
AND NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo = 'PF-80');

INSERT INTO equipamentos (categoria_id, nome, marca, modelo, descricao, valor_diaria, quantidade_total)
SELECT c.id, 'Empilhadeira elétrica', 'Demo Industrial', 'EM-25',
       'Equipamento demonstrativo para movimentação interna de cargas.', 430.00, 4
FROM categorias c WHERE c.slug = 'movimentacao-de-cargas'
AND NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo = 'EM-25');

INSERT INTO equipamentos (categoria_id, nome, marca, modelo, descricao, valor_diaria, quantidade_total)
SELECT c.id, 'Prensa hidráulica', 'Demo Industrial', 'PH-60',
       'Equipamento demonstrativo para operações de prensagem.', 680.00, 2
FROM categorias c WHERE c.slug = 'prensagem'
AND NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo = 'PH-60');

INSERT INTO equipamentos (categoria_id, nome, marca, modelo, descricao, valor_diaria, quantidade_total)
SELECT c.id, 'Compressor industrial', 'Demo Industrial', 'CI-30',
       'Equipamento demonstrativo para fornecimento de ar comprimido.', 220.00, 5
FROM categorias c WHERE c.slug = 'equipamentos-industriais'
AND NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo = 'CI-30');

-- Crie a primeira conta de administrador por processo controlado e insira
-- somente um hash BCrypt válido em senha_hash. Não há senha padrão no SQL.












-- Adiciona categorias e equipamentos demonstrativos sem apagar dados.
-- Idempotente: categorias usam slug único e equipamentos usam modelo único.
USE wattron;

INSERT INTO categorias (nome, slug, descricao) VALUES
 ('Geração de energia','geracao-de-energia','Geradores para alimentação elétrica temporária em obras e operações industriais.'),
 ('Compactação','compactacao','Equipamentos para compactar solo e pavimentos em diferentes frentes de obra.')
ON DUPLICATE KEY UPDATE descricao=VALUES(descricao);

UPDATE equipamentos SET imagem_url='/images/equipamentos/escavadeira-hidraulica.jpg' WHERE modelo='EX-200';
UPDATE equipamentos SET imagem_url='/images/equipamentos/perfuratriz-industrial.jpg' WHERE modelo='PF-80';
UPDATE equipamentos SET imagem_url='/images/equipamentos/empilhadeira-eletrica.jpg' WHERE modelo='EM-25';
UPDATE equipamentos SET imagem_url='/images/equipamentos/prensa-hidraulica.jpg' WHERE modelo='PH-60';
UPDATE equipamentos SET imagem_url='/images/equipamentos/compressor-industrial.jpg' WHERE modelo='CI-30';
UPDATE equipamentos SET imagem_url='/images/equipamentos/pa-carregadeira.jpg' WHERE modelo='PC-180';
UPDATE equipamentos SET imagem_url='/images/equipamentos/trator-esteiras.jpg' WHERE modelo='TE-140';
UPDATE equipamentos SET imagem_url='/images/equipamentos/retroescavadeira.jpg' WHERE modelo='RT-90';
UPDATE equipamentos SET imagem_url='/images/equipamentos/empilhadeira-combustao.jpg' WHERE modelo='EC-30';
UPDATE equipamentos SET imagem_url='/images/equipamentos/plataforma-elevatoria.jpg' WHERE modelo='PE-12';
UPDATE equipamentos SET imagem_url='/images/equipamentos/transpaleteira-eletrica.jpg' WHERE modelo='TP-20';
UPDATE equipamentos SET imagem_url='/images/equipamentos/martelete-demolidor.jpg' WHERE modelo='MD-45';
UPDATE equipamentos SET imagem_url='/images/equipamentos/perfurador-de-solo.jpg' WHERE modelo='PS-52';
UPDATE equipamentos SET imagem_url='/images/equipamentos/gerador-diesel.jpg' WHERE modelo='GD-75';
UPDATE equipamentos SET imagem_url='/images/equipamentos/gerador-portatil.jpg' WHERE modelo='GP-08';
UPDATE equipamentos SET imagem_url='/images/equipamentos/maquina-de-solda.jpg' WHERE modelo='MS-350';
UPDATE equipamentos SET imagem_url='/images/equipamentos/rolo-compactador.jpg' WHERE modelo='RC-12';
UPDATE equipamentos SET imagem_url='/images/equipamentos/placa-vibratoria.jpg' WHERE modelo='PV-90';

UPDATE equipamentos SET nome='Retroescavadeira', descricao='Retroescavadeira demonstrativa com caçamba frontal e braço traseiro para valas, carregamento e serviços urbanos.' WHERE modelo='RT-90';
UPDATE equipamentos SET nome='Pá carregadeira', descricao='Pá carregadeira articulada para movimentação de agregados, alimentação de britadores e limpeza de pátios.' WHERE modelo='PC-180';
UPDATE equipamentos SET nome='Trator de esteiras', descricao='Trator de esteiras com lâmina frontal para nivelamento, abertura de acessos e empurramento de solo.' WHERE modelo='TE-140';
UPDATE equipamentos SET nome='Empilhadeira a combustão', descricao='Empilhadeira contrabalançada para carga e descarga em áreas externas e pátios industriais.' WHERE modelo='EC-30';
UPDATE equipamentos SET nome='Plataforma elevatória', descricao='Plataforma articulada para acesso de equipes a pontos elevados em instalações e manutenção.' WHERE modelo='PE-12';
UPDATE equipamentos SET nome='Transpaleteira elétrica', descricao='Transpaleteira elétrica compacta para deslocamento horizontal de paletes em armazéns.' WHERE modelo='TP-20';
UPDATE equipamentos SET nome='Martelete demolidor', descricao='Martelete eletropneumático de alta energia para demolição localizada de concreto e alvenaria.' WHERE modelo='MD-45';
UPDATE equipamentos SET nome='Perfurador de solo', descricao='Perfurador portátil para furos de fundação, cercamento e instalação de postes em solo.' WHERE modelo='PS-52';
UPDATE equipamentos SET nome='Gerador a diesel', descricao='Grupo gerador silenciado para alimentação temporária de ferramentas, iluminação e estruturas de obra.' WHERE modelo='GD-75';
UPDATE equipamentos SET nome='Gerador portátil', descricao='Gerador portátil para cargas leves, apoio de campo e operações em locais sem rede elétrica.' WHERE modelo='GP-08';
UPDATE equipamentos SET nome='Compressor industrial', descricao='Compressor industrial para linhas pneumáticas, oficinas e manutenção de equipamentos.' WHERE modelo='CI-30';
UPDATE equipamentos SET nome='Prensa hidráulica', descricao='Prensa hidráulica demonstrativa para operações industriais de conformação e montagem.' WHERE modelo='PH-60';
UPDATE equipamentos SET nome='Máquina de solda', descricao='Fonte inversora trifásica para trabalhos de soldagem e reparo em estruturas industriais.' WHERE modelo='MS-350';
UPDATE equipamentos SET nome='Rolo compactador', descricao='Rolo vibratório tandem para compactação de camadas de base, estacionamentos e vias de acesso.' WHERE modelo='RC-12';
UPDATE equipamentos SET nome='Placa vibratória', descricao='Placa reversível para compactação de valas, calçadas e áreas confinadas com controle de deslocamento.' WHERE modelo='PV-90';

INSERT INTO equipamentos (categoria_id,nome,marca,modelo,descricao,valor_diaria,quantidade_total)
SELECT c.id,p.nome,'Wattron Demo',p.modelo,p.descricao,p.preco,p.qtd FROM categorias c JOIN (
 SELECT 'terraplanagem' slug,'Retroescavadeira' nome,'RT-90' modelo,'Retroescavadeira demonstrativa com caçamba frontal e braço traseiro para valas, carregamento e serviços urbanos.' descricao,780.00 preco,3 qtd UNION ALL
 SELECT 'terraplanagem','Pá carregadeira','PC-180','Pá carregadeira articulada para movimentação de agregados, alimentação de britadores e limpeza de pátios.',1020.00,2 UNION ALL
 SELECT 'terraplanagem','Trator de esteiras','TE-140','Trator de esteiras com lâmina frontal para nivelamento, abertura de acessos e empurramento de solo.',1180.00,2 UNION ALL
 SELECT 'movimentacao-de-cargas','Empilhadeira a combustão','EC-30','Empilhadeira contrabalançada para carga e descarga em áreas externas e pátios industriais.',390.00,4 UNION ALL
 SELECT 'movimentacao-de-cargas','Plataforma elevatória','PE-12','Plataforma articulada para acesso de equipes a pontos elevados em instalações e manutenção.',540.00,2 UNION ALL
 SELECT 'movimentacao-de-cargas','Transpaleteira elétrica','TP-20','Transpaleteira elétrica compacta para deslocamento horizontal de paletes em armazéns.',185.00,5 UNION ALL
 SELECT 'perfuracao','Martelete demolidor','MD-45','Martelete eletropneumático de alta energia para demolição localizada de concreto e alvenaria.',145.00,6 UNION ALL
 SELECT 'perfuracao','Perfurador de solo','PS-52','Perfurador portátil para furos de fundação, cercamento e instalação de postes em solo.',95.00,4 UNION ALL
 SELECT 'geracao-de-energia','Gerador a diesel','GD-75','Grupo gerador silenciado para alimentação temporária de ferramentas, iluminação e estruturas de obra.',460.00,3 UNION ALL
 SELECT 'geracao-de-energia','Gerador portátil','GP-08','Gerador portátil para cargas leves, apoio de campo e operações em locais sem rede elétrica.',110.00,5 UNION ALL
 SELECT 'equipamentos-industriais','Máquina de solda','MS-350','Fonte inversora trifásica para soldagem industrial com ajuste de corrente e ciclo de trabalho demonstrativo.',130.00,4 UNION ALL
 SELECT 'compactacao','Rolo compactador','RC-12','Rolo vibratório tandem para compactação de camadas de base, estacionamentos e vias de acesso.',620.00,2 UNION ALL
 SELECT 'compactacao','Placa vibratória','PV-90','Placa reversível para compactação de valas, calçadas e áreas confinadas com controle de deslocamento.',160.00,5
) p ON c.slug=p.slug
WHERE NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo=p.modelo);

UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('motor','Diesel demonstrativo','potencia','150 hp','profundidade','6,0 m') WHERE modelo='EX-200' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('capacidade','2,5 t','altura_mastro','4,5 m','energia','Elétrica') WHERE modelo='EM-25' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('vazao','30 m³/min','pressao','8 bar','reservatorio','500 L') WHERE modelo='CI-30' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('forca','60 tf','curso','500 mm','acionamento','Hidráulico') WHERE modelo='PH-60' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('profundidade','80 m','diametro','150 mm','montagem','Esteiras') WHERE modelo='PF-80' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('caçamba','1,0 m³','profundidade','4,2 m','tracao','4x4') WHERE modelo='RT-90' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('caçamba','2,8 m³','carga_operacional','3,0 t','motor','Diesel') WHERE modelo='PC-180' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('potencia','140 hp','largura_lamina','3,2 m','esteiras','Baixa pressão') WHERE modelo='TE-140' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('capacidade','3,0 t','altura_elevacao','4,0 m','combustivel','GLP') WHERE modelo='EC-30' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('altura_trabalho','12 m','alcance_horizontal','6,5 m','tipo','Articulada') WHERE modelo='PE-12' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('capacidade','2,0 t','bateria','24 V','largura_garfos','680 mm') WHERE modelo='TP-20' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('energia_impacto','45 J','potencia','1.700 W','tensao','220 V') WHERE modelo='MD-45' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('motor','52 cc','diametro_maximo','300 mm','partida','Manual') WHERE modelo='PS-52' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('potencia','75 kVA','tanque','180 L','tensao','220/380 V') WHERE modelo='GD-75' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('potencia','8 kVA','tanque','15 L','tensao','220 V') WHERE modelo='GP-08' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('corrente','350 A','ciclo_trabalho','60%','alimentacao','Trifásica') WHERE modelo='MS-350' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('largura','1.200 mm','peso','1,2 t','vibracao','Dupla frequência') WHERE modelo='RC-12' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('forca_centrifuga','90 kN','peso','90 kg','placa','Reversível') WHERE modelo='PV-90' AND especificacoes_json IS NULL;
