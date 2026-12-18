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
