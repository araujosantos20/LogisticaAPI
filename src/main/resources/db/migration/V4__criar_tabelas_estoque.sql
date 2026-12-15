CREATE TABLE estoque (
                         id                BIGSERIAL PRIMARY KEY,
                         produto_id        BIGINT  NOT NULL REFERENCES produto(id),
                         armazem_id        BIGINT  NOT NULL REFERENCES armazem(id),
                         quantidade        INTEGER NOT NULL DEFAULT 0 CHECK (quantidade >= 0),
                         quantidade_minima INTEGER NOT NULL DEFAULT 0 CHECK (quantidade_minima >= 0),
                         CONSTRAINT uk_estoque_produto_armazem UNIQUE (produto_id, armazem_id)
);

CREATE TABLE movimentacao_estoque (
                                      id                   BIGSERIAL PRIMARY KEY,
                                      estoque_id           BIGINT      NOT NULL REFERENCES estoque(id),
                                      tipo                 VARCHAR(20) NOT NULL CHECK (tipo IN ('ENTRADA', 'SAIDA', 'AJUSTE')),
                                      quantidade           INTEGER     NOT NULL CHECK (quantidade >= 0),
                                      quantidade_anterior  INTEGER     NOT NULL,
                                      quantidade_posterior INTEGER     NOT NULL,
                                      motivo               VARCHAR(255),
                                      criado_em            TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_movimentacao_estoque_id ON movimentacao_estoque (estoque_id);