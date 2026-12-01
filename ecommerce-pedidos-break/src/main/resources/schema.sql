-- =====================================================================
-- schema.sql - fonte da verdade do banco (Aulas 12 e 13)
--
-- Como usar com o MySQL da turma (o Spring NÃO executa este arquivo em MySQL):
--   CREATE DATABASE IF NOT EXISTS ecommerce;
--   USE ecommerce;
--   SOURCE schema.sql;
-- Nos testes, o H2 em memória executa o arquivo sozinho.
--
-- Regras seguidas:
--   * dinheiro é DECIMAL(10,2), nunca DOUBLE (Aula 12)
--   * UNIQUE e CHECK são a segunda linha de defesa, caso alguém grave por fora do Java
--   * política de exclusão decidida e registrada em cada chave estrangeira (Aula 13)
--   * a coluna "versao" é o controle de concorrência otimista (@Version)
--   * "atualizado_em" é a auditoria da última alteração, preenchida pelo sistema
-- =====================================================================

CREATE TABLE IF NOT EXISTS produto (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    codigo        VARCHAR(30)   NOT NULL,
    nome          VARCHAR(120)  NOT NULL,
    descricao     VARCHAR(255)  NOT NULL DEFAULT '',
    preco         DECIMAL(10,2) NOT NULL,
    quantidade    INT           NOT NULL DEFAULT 0,
    -- soft delete: o produto sai de linha mas continua nos pedidos antigos
    ativo         BOOLEAN       NOT NULL DEFAULT TRUE,
    versao        BIGINT        NOT NULL DEFAULT 0,
    atualizado_em DATETIME      NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_produto_codigo UNIQUE (codigo),
    CONSTRAINT uk_produto_nome UNIQUE (nome),
    CONSTRAINT ck_produto_preco CHECK (preco >= 0),
    CONSTRAINT ck_produto_quantidade CHECK (quantidade >= 0)
);

CREATE TABLE IF NOT EXISTS cliente (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(120) NOT NULL,
    documento     VARCHAR(14)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    telefone      VARCHAR(20)  NULL,
    -- endereço é opcional: as colunas aceitam nulo
    logradouro    VARCHAR(150) NULL,
    numero        VARCHAR(20)  NULL,
    cidade        VARCHAR(80)  NULL,
    uf            VARCHAR(2)   NULL,
    cep           VARCHAR(9)   NULL,
    versao        BIGINT       NOT NULL DEFAULT 0,
    atualizado_em DATETIME     NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_documento UNIQUE (documento),
    CONSTRAINT uk_cliente_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS pedido (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    numero          VARCHAR(30) NOT NULL,
    cliente_id      BIGINT      NOT NULL,
    data_criacao    DATETIME    NOT NULL,
    situacao        VARCHAR(20) NOT NULL,
    forma_pagamento VARCHAR(30) NULL,
    data_pagamento  DATETIME    NULL,
    versao          BIGINT      NOT NULL DEFAULT 0,
    atualizado_em   DATETIME    NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_pedido_numero UNIQUE (numero),
    CONSTRAINT ck_pedido_situacao
        CHECK (situacao IN ('ABERTO', 'PAGO', 'ENVIADO', 'ENTREGUE', 'CANCELADO')),
    -- Cliente -> Pedido: RESTRICT. O histórico de vendas não pode sumir junto com o cadastro.
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS item_pedido (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    pedido_id       BIGINT        NOT NULL,
    produto_id      BIGINT        NOT NULL,
    quantidade      INT           NOT NULL,
    -- preço cobrado na data da venda: mudar o produto depois não altera o pedido antigo
    preco_praticado DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_item_quantidade CHECK (quantidade > 0),
    CONSTRAINT ck_item_preco CHECK (preco_praticado >= 0),
    -- Pedido -> ItemPedido: CASCADE. Composição: o item não existe fora do pedido.
    CONSTRAINT fk_item_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id) ON DELETE CASCADE,
    -- Produto -> ItemPedido: RESTRICT (+ soft delete). O pedido antigo precisa do produto vendido.
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id)
        REFERENCES produto (id) ON DELETE RESTRICT
);

-- Índices: o MySQL (InnoDB) e o H2 já criam um índice para cada chave estrangeira acima,
-- e CREATE INDEX não aceita IF NOT EXISTS no MySQL (o script precisa poder rodar de novo).
