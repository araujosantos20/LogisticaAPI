CREATE TABLE pedido (
                        id                  BIGSERIAL PRIMARY KEY,
                        cliente_id          BIGINT      NOT NULL REFERENCES cliente(id),
                        armazem_id          BIGINT      NOT NULL REFERENCES armazem(id),
                        status              VARCHAR(20) NOT NULL CHECK (status IN
                                                                        ('CRIADO','CONFIRMADO','SEPARADO','EM_TRANSITO','ENTREGUE','CANCELADO')),
                        total               NUMERIC(12,2) NOT NULL CHECK (total >= 0),
                        motivo_cancelamento VARCHAR(255),
                        criado_em           TIMESTAMP   NOT NULL DEFAULT NOW(),
                        atualizado_em       TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE TABLE item_pedido (
                             id             BIGSERIAL PRIMARY KEY,
                             pedido_id      BIGINT        NOT NULL REFERENCES pedido(id),
                             produto_id     BIGINT        NOT NULL REFERENCES produto(id),
                             quantidade     INTEGER       NOT NULL CHECK (quantidade > 0),
                             preco_unitario NUMERIC(12,2) NOT NULL CHECK (preco_unitario >= 0),
                             CONSTRAINT uk_item_pedido_produto UNIQUE (pedido_id, produto_id)
);

CREATE TABLE entrega (
                         id               BIGSERIAL PRIMARY KEY,
                         pedido_id        BIGINT       NOT NULL UNIQUE REFERENCES pedido(id),
                         transportadora   VARCHAR(100) NOT NULL,
                         codigo_rastreio  VARCHAR(50),
                         previsao_entrega DATE         NOT NULL,
                         data_entrega     TIMESTAMP,
                         criado_em        TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pedido_status  ON pedido (status);
CREATE INDEX idx_pedido_cliente ON pedido (cliente_id);
CREATE INDEX idx_item_pedido_pedido ON item_pedido (pedido_id);