-- nassauTickets - estrutura inicial do banco de dados (PostgreSQL)

CREATE TABLE usuario (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    login       VARCHAR(60)  NOT NULL UNIQUE,
    senha_hash  VARCHAR(100) NOT NULL,
    perfil      VARCHAR(20)  NOT NULL CHECK (perfil IN ('ATENDENTE', 'GESTOR')),
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE guiche (
    id         BIGSERIAL PRIMARY KEY,
    numero     INTEGER     NOT NULL UNIQUE,
    descricao  VARCHAR(80),
    ativo      BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE senha (
    id                     BIGSERIAL PRIMARY KEY,
    codigo                 VARCHAR(16) NOT NULL UNIQUE,      -- YYMMDD-PPSQ
    tipo                   VARCHAR(2)  NOT NULL CHECK (tipo IN ('SP', 'SG', 'SE')),
    sequencia              INTEGER     NOT NULL,
    data_referencia        DATE        NOT NULL,
    status                 VARCHAR(20) NOT NULL,
    emitida_em             TIMESTAMP   NOT NULL,
    primeira_chamada_em    TIMESTAMP,
    segunda_chamada_em     TIMESTAMP,
    ultima_chamada_em      TIMESTAMP,
    inicio_atendimento_em  TIMESTAMP,
    fim_atendimento_em     TIMESTAMP,
    encerrada_em           TIMESTAMP,                        -- não compareceu / descartada
    guiche_id              BIGINT REFERENCES guiche (id),
    atendente_id           BIGINT REFERENCES usuario (id),
    version                BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT uk_senha_dia_tipo_seq UNIQUE (data_referencia, tipo, sequencia)
);

CREATE INDEX idx_senha_fila ON senha (data_referencia, status, tipo, sequencia);
CREATE INDEX idx_senha_chamada ON senha (data_referencia, ultima_chamada_em);
CREATE INDEX idx_senha_guiche_status ON senha (guiche_id, status);

-- Sequência diária por tipo de senha (reinicia todo dia)
CREATE TABLE sequencia_diaria (
    data_referencia DATE       NOT NULL,
    tipo            VARCHAR(2) NOT NULL,
    ultimo          INTEGER    NOT NULL,
    PRIMARY KEY (data_referencia, tipo)
);

-- Linha única usada como trava (SELECT ... FOR UPDATE) para a alternância de prioridades
CREATE TABLE controle_fila (
    id                   SMALLINT PRIMARY KEY,
    ultimo_tipo_chamado  VARCHAR(2),
    atualizado_em        TIMESTAMP
);
INSERT INTO controle_fila (id) VALUES (1);

-- Histórico de transições de estado (auditoria)
CREATE TABLE evento_senha (
    id               BIGSERIAL PRIMARY KEY,
    senha_id         BIGINT      NOT NULL REFERENCES senha (id),
    status_anterior  VARCHAR(20),
    status_novo      VARCHAR(20) NOT NULL,
    ocorrido_em      TIMESTAMP   NOT NULL,
    usuario_id       BIGINT REFERENCES usuario (id),
    guiche_id        BIGINT REFERENCES guiche (id),
    observacao       VARCHAR(200)
);

CREATE INDEX idx_evento_senha ON evento_senha (senha_id);
