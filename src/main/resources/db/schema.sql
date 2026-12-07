CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS fonte_chunk (
    id            BIGSERIAL PRIMARY KEY,
    repositorio   TEXT        NOT NULL,
    commit_sha    CHAR(40)    NOT NULL,
    caminho       TEXT        NOT NULL,
    linha_inicio  INTEGER     NOT NULL,
    linha_fim     INTEGER     NOT NULL,
    conteudo      TEXT        NOT NULL,
    embedding     vector(1024) NOT NULL,
    modelo_digest TEXT        NOT NULL,
    criado_em     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fonte_chunk_unico UNIQUE (repositorio, commit_sha, caminho, linha_inicio, linha_fim),
    CONSTRAINT fonte_chunk_linhas CHECK (linha_inicio >= 1 AND linha_fim >= linha_inicio)
);

CREATE INDEX IF NOT EXISTS fonte_chunk_embedding_idx
    ON fonte_chunk USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 128);
-- Para melhor recall: SET LOCAL hnsw.ef_search = 100; (default é 40)
