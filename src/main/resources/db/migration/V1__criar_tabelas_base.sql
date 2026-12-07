CREATE TABLE produto (
                         id BIGSERIAL PRIMARY KEY,
                         sku VARCHAR(50)  NOT NULL UNIQUE,
                         nome VARCHAR(150) NOT NULL,
                         categoria VARCHAR(80),
                         preco NUMERIC(12,2) NOT NULL CHECK (preco >= 0),
                         ativo BOOLEAN NOT NULL DEFAULT TRUE,
                         criado_em TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE armazem (
                         id BIGSERIAL PRIMARY KEY,
                         nome VARCHAR(100) NOT NULL UNIQUE,
                         localizacao VARCHAR(200)
);

CREATE TABLE cliente (
                         id BIGSERIAL PRIMARY KEY,
                         nome VARCHAR(150) NOT NULL,
                         documento VARCHAR(20)  NOT NULL UNIQUE,
                         email VARCHAR(150),
                         endereco VARCHAR(255)
);