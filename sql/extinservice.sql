-- ============================================================
-- ExtinService - Projeto Integrador (Etapa 4)
-- Script do banco de dados MySQL
-- Abrir no MySQL Workbench e executar tudo (Ctrl+Shift+Enter)
-- ============================================================

DROP DATABASE IF EXISTS extinservice;
CREATE DATABASE extinservice CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE extinservice;

-- usuarios do sistema (RF010 - login com permissoes)
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(30) NOT NULL UNIQUE,
    senha_hash CHAR(64) NOT NULL,            -- SHA-256, nao guarda a senha pura
    perfil ENUM('GERENTE','FINANCEIRO','TECNICO','ATENDENTE','ESTOQUISTA') NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

-- RF001 - cadastro de clientes
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    tipo ENUM('RESIDENCIA','COMERCIO','CONDOMINIO','ESCOLA','INDUSTRIA') NOT NULL,
    documento VARCHAR(20) NOT NULL UNIQUE,   -- CPF ou CNPJ
    telefone VARCHAR(20),
    email VARCHAR(100),
    endereco VARCHAR(150),
    cidade VARCHAR(60)
);

-- RF002 - cadastro de extintores (numero de serie unico = regra de negocio)
CREATE TABLE extintores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_serie VARCHAR(30) NOT NULL UNIQUE,
    tipo ENUM('PQS','CO2','AGUA','ESPUMA') NOT NULL,
    capacidade VARCHAR(20) NOT NULL,
    fabricante VARCHAR(60) NOT NULL,
    data_validade DATE NOT NULL,
    cliente_id INT NOT NULL,
    CONSTRAINT fk_ext_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
);

-- RF004 - ordens de servico
CREATE TABLE ordens_servico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    extintor_id INT NOT NULL,
    tipo_servico ENUM('RECARGA','MANUTENCAO','INSPECAO','TESTE_HIDROSTATICO') NOT NULL,
    status ENUM('ABERTA','EM_ANDAMENTO','CONCLUIDA','CANCELADA') NOT NULL DEFAULT 'ABERTA',
    data_abertura DATE NOT NULL,
    data_conclusao DATE NULL,
    teste_validado BOOLEAN NOT NULL DEFAULT FALSE,
    observacoes VARCHAR(255),
    justificativa_cancelamento VARCHAR(255),   -- RNF006: nao apaga, cancela com justificativa
    CONSTRAINT fk_os_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_os_extintor FOREIGN KEY (extintor_id) REFERENCES extintores(id)
);

-- RF007 - certificados (um por OS concluida)
CREATE TABLE certificados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    os_id INT NOT NULL UNIQUE,
    numero VARCHAR(20) NOT NULL UNIQUE,
    data_emissao DATE NOT NULL,
    nova_validade DATE NOT NULL,
    CONSTRAINT fk_cert_os FOREIGN KEY (os_id) REFERENCES ordens_servico(id)
);

-- ------------------------------------------------------------
-- DADOS INICIAIS PARA TESTE
-- senha de todos os usuarios: 123456
-- ------------------------------------------------------------
INSERT INTO usuarios (nome, login, senha_hash, perfil) VALUES
('Mariéllen Ramos Teixeira', 'admin',      SHA2('123456',256), 'GERENTE'),
('Carlos Financeiro',        'financeiro', SHA2('123456',256), 'FINANCEIRO'),
('João Técnico',             'tecnico',    SHA2('123456',256), 'TECNICO'),
('Ana Atendente',            'atendente',  SHA2('123456',256), 'ATENDENTE'),
('Pedro Estoquista',         'estoque',    SHA2('123456',256), 'ESTOQUISTA');

INSERT INTO clientes (nome, tipo, documento, telefone, email, endereco, cidade) VALUES
('Mercado Boa Compra',           'COMERCIO',   '12.345.678/0001-90', '(13) 3821-1000',  'contato@boacompra.com.br',  'Rua XV de Novembro, 120', 'Registro'),
('Condomínio Jardim das Flores', 'CONDOMINIO', '23.456.789/0001-01', '(13) 3821-2000',  'sindico@jardimflores.com',  'Av. Brasil, 450',         'Registro'),
('Escola Municipal Monteiro',    'ESCOLA',     '34.567.890/0001-12', '(13) 3822-3000',  'secretaria@monteiro.edu.br','Rua das Acácias, 80',     'Registro'),
('Indústria de Chá Vale',        'INDUSTRIA',  '45.678.901/0001-23', '(13) 3822-4000',  'compras@chavale.com.br',    'Rodovia BR-116, km 460',  'Registro'),
('Maria Aparecida Santos',       'RESIDENCIA', '123.456.789-09',     '(13) 99701-5555', 'maria.santos@email.com',    'Rua das Palmeiras, 33',   'Sete Barras');

INSERT INTO extintores (numero_serie, tipo, capacidade, fabricante, data_validade, cliente_id) VALUES
('EXT-0001', 'PQS',    '4 kg',  'Kidde Brasil', DATE_ADD(CURDATE(), INTERVAL 200 DAY), 1),
('EXT-0002', 'CO2',    '6 kg',  'Resil',        DATE_ADD(CURDATE(), INTERVAL 20 DAY),  1),
('EXT-0003', 'AGUA',   '10 L',  'Buckup',       DATE_SUB(CURDATE(), INTERVAL 15 DAY),  2),
('EXT-0004', 'PQS',    '12 kg', 'Kidde Brasil', DATE_ADD(CURDATE(), INTERVAL 25 DAY),  3),
('EXT-0005', 'ESPUMA', '9 L',   'Resil',        DATE_ADD(CURDATE(), INTERVAL 300 DAY), 4),
('EXT-0006', 'PQS',    '4 kg',  'Buckup',       DATE_ADD(CURDATE(), INTERVAL 90 DAY),  5);

INSERT INTO ordens_servico (cliente_id, extintor_id, tipo_servico, status, data_abertura, data_conclusao, teste_validado, observacoes) VALUES
(2, 3, 'RECARGA',            'ABERTA',       CURDATE(),                          NULL, FALSE, 'Extintor vencido, cliente pediu urgência'),
(1, 2, 'INSPECAO',           'EM_ANDAMENTO', DATE_SUB(CURDATE(), INTERVAL 2 DAY), NULL, FALSE, 'Inspeção semestral'),
(3, 4, 'TESTE_HIDROSTATICO', 'ABERTA',       DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL, FALSE, 'Teste de 5 anos');
