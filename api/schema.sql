-- Banco de dados: achados_perdidos (PostgreSQL)
-- A API também cria esta tabela sozinha na primeira execução,
-- mas este script documenta a estrutura para o professor.

CREATE TABLE IF NOT EXISTS itens (
    id         SERIAL PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    descricao  TEXT         NOT NULL DEFAULT '',
    categoria  VARCHAR(50)  NOT NULL DEFAULT '',
    local      VARCHAR(100) NOT NULL,
    tipo       VARCHAR(10)  NOT NULL CHECK (tipo IN ('PERDIDO', 'ENCONTRADO')),
    contato    VARCHAR(100) NOT NULL,
    devolvido  BOOLEAN      NOT NULL DEFAULT FALSE
);
