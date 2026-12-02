CREATE DATABASE IF NOT EXISTS dgrill
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dgrill;

CREATE TABLE IF NOT EXISTS produto (
    id         BIGINT         NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(255)   NOT NULL,
    quantidade INT            NOT NULL,
    categoria  VARCHAR(255)   NOT NULL,
    preco      DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pedido (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    produto_id   BIGINT         NOT NULL,
    quantidade   INT            NOT NULL,
    valor_total  DECIMAL(10, 2) NOT NULL,
    realizado_em DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedido_produto FOREIGN KEY (produto_id) REFERENCES produto (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'Lanche No Espeto', 10, 'Espetinho', 12.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Lanche No Espeto');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'D''grill Furioso', 10, 'Lanche', 22.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'D''grill Furioso');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'Hambúrguer D''grill', 10, 'Lanche', 18.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Hambúrguer D''grill');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'D'' na Quebrada', 10, 'Lanche', 24.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'D'' na Quebrada');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'Coca Cola', 10, 'Bebida', 6.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Coca Cola');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'D'' grill Churras', 10, 'Lanche', 26.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'D'' grill Churras');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'Big D''grill', 10, 'Lanche', 28.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Big D''grill');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'Marmita Tradicional', 10, 'Marmita', 20.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Marmita Tradicional');

INSERT INTO produto (nome, quantidade, categoria, preco)
SELECT 'Espetinho de Carne', 10, 'Espetinho', 8.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Espetinho de Carne');

SELECT * FROM produto ORDER BY id;
