CREATE TABLE compartimentos (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(2) NOT NULL UNIQUE,
    ultimo_tipo VARCHAR(20),
    ultima_movimentacao DATETIME(6),
    CONSTRAINT ck_compartimento_nome CHECK (nome IN ('C1', 'C2', 'C3', 'C4', 'C5')),
    CONSTRAINT ck_compartimento_tipo CHECK (ultimo_tipo IN ('SECO', 'LIQUIDO', 'REFRIGERADO')),
    CONSTRAINT ck_compartimento_mov CHECK (
        (ultimo_tipo IS NULL AND ultima_movimentacao IS NULL)
        OR (ultimo_tipo IS NOT NULL AND ultima_movimentacao IS NOT NULL)
    )
) ENGINE=InnoDB;

CREATE TABLE ingredientes (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    quantidade DECIMAL(12,3) NOT NULL,
    compartimento_id VARCHAR(36) NOT NULL,
    CONSTRAINT fk_ingrediente_compartimento FOREIGN KEY (compartimento_id) REFERENCES compartimentos (id),
    CONSTRAINT ck_ingrediente_tipo CHECK (tipo IN ('SECO', 'LIQUIDO', 'REFRIGERADO')),
    CONSTRAINT ck_ingrediente_quantidade CHECK (quantidade >= 0),
    INDEX ix_ingrediente_compartimento (compartimento_id, quantidade),
    INDEX ix_ingrediente_tipo (tipo, quantidade)
) ENGINE=InnoDB;

CREATE TABLE movimentacoes (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    ingrediente_id VARCHAR(36) NOT NULL,
    compartimento_id VARCHAR(36) NOT NULL,
    tipo_ingrediente VARCHAR(20) NOT NULL,
    operacao VARCHAR(10) NOT NULL,
    quantidade DECIMAL(12,3) NOT NULL,
    data DATETIME(6) NOT NULL,
    responsavel VARCHAR(120) NOT NULL,
    CONSTRAINT fk_mov_ingrediente FOREIGN KEY (ingrediente_id) REFERENCES ingredientes (id),
    CONSTRAINT fk_mov_compartimento FOREIGN KEY (compartimento_id) REFERENCES compartimentos (id),
    CONSTRAINT ck_mov_tipo CHECK (tipo_ingrediente IN ('SECO', 'LIQUIDO', 'REFRIGERADO')),
    CONSTRAINT ck_mov_operacao CHECK (operacao IN ('ENTRADA', 'SAIDA')),
    CONSTRAINT ck_mov_quantidade CHECK (quantidade > 0),
    INDEX ix_mov_data (data, compartimento_id, id),
    INDEX ix_mov_compartimento (compartimento_id, data, id)
) ENGINE=InnoDB;

INSERT INTO compartimentos (id, nome) VALUES
    ('00000000-0000-0000-0000-000000000001', 'C1'),
    ('00000000-0000-0000-0000-000000000002', 'C2'),
    ('00000000-0000-0000-0000-000000000003', 'C3'),
    ('00000000-0000-0000-0000-000000000004', 'C4'),
    ('00000000-0000-0000-0000-000000000005', 'C5');
