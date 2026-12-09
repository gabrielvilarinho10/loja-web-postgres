-- =============================================================
-- Loja Web - esquema do banco de dados (PostgreSQL)
--
-- Este script é executado automaticamente na inicialização da
-- aplicação (AplicacaoListener). Ele é idempotente: pode ser
-- executado várias vezes sem duplicar tabelas ou dados.
--
-- Antes (em execução local sem Docker/Codespaces), crie o banco:
--   CREATE DATABASE loja_web ENCODING 'UTF8';
-- =============================================================

CREATE TABLE IF NOT EXISTS usuario (
    id    SERIAL       PRIMARY KEY,
    nome  VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN      NOT NULL DEFAULT TRUE
);

ALTER TABLE usuario ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT TRUE;

-- E-mail único sem diferenciar maiúsculas/minúsculas
CREATE UNIQUE INDEX IF NOT EXISTS uk_usuario_email ON usuario (LOWER(email));

CREATE TABLE IF NOT EXISTS produto (
    id        SERIAL         PRIMARY KEY,
    nome      VARCHAR(120)   NOT NULL,
    descricao VARCHAR(500),
    preco     NUMERIC(12, 2) NOT NULL CHECK (preco >= 0),
    ativo     BOOLEAN        NOT NULL DEFAULT TRUE
);

ALTER TABLE produto ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE IF NOT EXISTS pedido (
    id         SERIAL         PRIMARY KEY,
    usuario_id INTEGER        NOT NULL REFERENCES usuario (id),
    data_hora  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      NUMERIC(12, 2) NOT NULL CHECK (total >= 0)
);

CREATE TABLE IF NOT EXISTS pedido_item (
    id             SERIAL         PRIMARY KEY,
    pedido_id      INTEGER        NOT NULL REFERENCES pedido (id) ON DELETE CASCADE,
    produto_id     INTEGER        NOT NULL REFERENCES produto (id),
    quantidade     INTEGER        NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(12, 2) NOT NULL CHECK (preco_unitario >= 0)
);

-- Produtos iniciais (somente se a tabela estiver vazia)
INSERT INTO produto (nome, descricao, preco, ativo)
SELECT v.nome, v.descricao, v.preco, TRUE
FROM (VALUES
        (1, 'Notebook',         'Notebook para trabalho e estudos.',    3500.00),
        (2, 'Mouse',            'Mouse óptico USB.',                    80.00),
        (3, 'Teclado Mecânico', 'Teclado mecânico para produtividade.', 250.00),
        (4, 'Monitor',          'Monitor para estação de trabalho.',    1200.00),
        (5, 'Headset',          'Headset para aulas e reuniões.',       180.00)
     ) AS v(ordem, nome, descricao, preco)
WHERE NOT EXISTS (SELECT 1 FROM produto)
ORDER BY v.ordem;

-- Usuários iniciais
INSERT INTO usuario (nome, email, senha, ativo)
SELECT 'Administrador', 'admin@test.com', 'admin123', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE LOWER(email) = 'admin@test.com');

INSERT INTO usuario (nome, email, senha, ativo)
SELECT 'Carlos Lima', 'carlos.lima@email.com', '123456', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE LOWER(email) = 'carlos.lima@email.com');

INSERT INTO usuario (nome, email, senha, ativo)
SELECT 'Ana Beatriz Santos', 'ana.beatriz@email.com', '123456', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE LOWER(email) = 'ana.beatriz@email.com');
