-- =============================================================
-- Loja Web - esquema do banco de dados (PostgreSQL)
--
-- Este script é executado automaticamente na inicialização da
-- aplicação (DatabaseInitializer). Ele é idempotente: pode ser
-- executado várias vezes sem duplicar tabelas ou dados.
--
-- Antes, crie o banco manualmente:
--   CREATE DATABASE loja_web ENCODING 'UTF8';
-- =============================================================

CREATE TABLE IF NOT EXISTS produto (
    id        SERIAL         PRIMARY KEY,
    nome      VARCHAR(120)   NOT NULL,
    descricao VARCHAR(500),
    preco     NUMERIC(12, 2) NOT NULL CHECK (preco >= 0)
);

CREATE TABLE IF NOT EXISTS usuario (
    id    SERIAL       PRIMARY KEY,
    nome  VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha VARCHAR(255) NOT NULL
);

-- E-mail único sem diferenciar maiúsculas/minúsculas
CREATE UNIQUE INDEX IF NOT EXISTS uk_usuario_email ON usuario (LOWER(email));

-- Produtos iniciais (somente se a tabela estiver vazia)
INSERT INTO produto (nome, descricao, preco)
SELECT v.nome, v.descricao, v.preco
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
INSERT INTO usuario (nome, email, senha)
SELECT 'Administrador', 'admin@test.com', 'admin123'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE LOWER(email) = 'admin@test.com');

INSERT INTO usuario (nome, email, senha)
SELECT 'Carlos Lima', 'carlos.lima@email.com', '123456'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE LOWER(email) = 'carlos.lima@email.com');

INSERT INTO usuario (nome, email, senha)
SELECT 'Ana Beatriz Santos', 'ana.beatriz@email.com', '123456'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE LOWER(email) = 'ana.beatriz@email.com');
