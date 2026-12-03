-- ============================================================
-- Migracion inicial — esquema del proyecto redesblockchain.com
-- Convencion: V{n}__{descripcion}.sql  (Flyway)
-- ============================================================

-- ---------- Identidad y panel ----------
CREATE TABLE app_user (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(200) NOT NULL UNIQUE,
    password_hash   VARCHAR(100) NOT NULL,
    display_name    VARCHAR(120) NOT NULL,
    failed_attempts INT          NOT NULL DEFAULT 0,
    locked_until    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE role (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE  -- ADMIN | EDITOR
);

CREATE TABLE user_role (
    user_id BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES role (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- ---------- Contenido ----------
CREATE TABLE category (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    slug       VARCHAR(140) NOT NULL UNIQUE
);

CREATE TABLE tag (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(80)  NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE article (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    slug         VARCHAR(220) NOT NULL UNIQUE,
    summary      VARCHAR(500),
    content_md   TEXT         NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'BORRADOR',
    category_id  BIGINT REFERENCES category (id) ON DELETE SET NULL,
    author_id    BIGINT REFERENCES app_user (id) ON DELETE SET NULL,
    published_at TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    version      BIGINT       NOT NULL DEFAULT 0,
    -- El indice parcial cubre el caso de uso real: listar solo lo publicado.
    -- Optimiza la consulta "articulos publicados ordenados por fecha" sin penalizar los borradores.
    CONSTRAINT article_status_chk CHECK (status IN ('BORRADOR', 'PUBLICADO', 'ARCHIVADO'))
);

CREATE INDEX idx_article_published ON article (published_at DESC) WHERE status = 'PUBLICADO';
CREATE INDEX idx_article_status    ON article (status);
CREATE INDEX idx_article_category  ON article (category_id);

CREATE TABLE article_tag (
    article_id BIGINT NOT NULL REFERENCES article (id) ON DELETE CASCADE,
    tag_id     BIGINT NOT NULL REFERENCES tag (id) ON DELETE CASCADE,
    PRIMARY KEY (article_id, tag_id)
);

CREATE TABLE article_revision (
    id          BIGSERIAL PRIMARY KEY,
    article_id  BIGINT NOT NULL REFERENCES article (id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    content_md  TEXT NOT NULL,
    created_by  BIGINT REFERENCES app_user (id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_revision_article ON article_revision (article_id, created_at DESC);

CREATE TABLE page (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    slug         VARCHAR(220) NOT NULL UNIQUE,
    content_md   TEXT         NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'BORRADOR',
    published_at TIMESTAMPTZ,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE glossary_term (
    id         BIGSERIAL PRIMARY KEY,
    term       VARCHAR(160) NOT NULL UNIQUE,
    slug       VARCHAR(180) NOT NULL UNIQUE,
    definition TEXT NOT NULL
);

-- ---------- Medios ----------
CREATE TABLE media_asset (
    id           BIGSERIAL PRIMARY KEY,
    filename     VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    size_bytes   BIGINT NOT NULL,
    width        INT,
    height       INT,
    storage_key  VARCHAR(255) NOT NULL UNIQUE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------- Dominio financiero (depositos y prestamos de un protocolo de lending DeFi) ----------
CREATE TABLE savings_plan (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(160) NOT NULL,
    kind            VARCHAR(20) NOT NULL DEFAULT 'DEPOSITO', -- DEPOSITO | PRESTAMO
    currency        CHAR(3) NOT NULL DEFAULT 'USDC',
    principal       NUMERIC(18, 2) NOT NULL,
    annual_rate     NUMERIC(8, 6) NOT NULL,
    term_months     INT,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE savings_movement (
    id         BIGSERIAL PRIMARY KEY,
    plan_id    BIGINT NOT NULL REFERENCES savings_plan (id) ON DELETE CASCADE,
    kind       VARCHAR(20) NOT NULL,  -- DEPOSITO | RETIRO | INTERES | AMORTIZACION | LIQUIDACION
    amount     NUMERIC(18, 2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_movement_plan ON savings_movement (plan_id, created_at DESC);

-- ---------- Comunidad ----------
CREATE TABLE subscriber (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(200) NOT NULL UNIQUE,
    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE contact_message (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(160) NOT NULL,
    email      VARCHAR(200) NOT NULL,
    subject    VARCHAR(200),
    body       TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_contact_created ON contact_message (created_at DESC);

-- ---------- Metricas propias ----------
CREATE TABLE page_view (
    article_id  BIGINT NOT NULL REFERENCES article (id) ON DELETE CASCADE,
    view_date   DATE NOT NULL,
    views       INT NOT NULL DEFAULT 0,
    PRIMARY KEY (article_id, view_date)
);

-- ---------- Eventos y auditoria ----------
CREATE TABLE outbox_event (
    id             BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(60) NOT NULL,
    aggregate_id   BIGINT NOT NULL,
    type           VARCHAR(80) NOT NULL,
    payload        JSONB NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    attempts       INT NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_outbox_status ON outbox_event (status, created_at);

CREATE TABLE audit_log (
    id          BIGSERIAL PRIMARY KEY,
    actor_id    BIGINT REFERENCES app_user (id) ON DELETE SET NULL,
    action      VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id   BIGINT,
    before_json JSONB,
    after_json  JSONB,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_entity ON audit_log (entity_type, entity_id, created_at DESC);

-- ---------- Busqueda de texto completo ----------
-- tsvector generado en la columna: PostgreSQL lo mantiene sincronizado con el contenido.
ALTER TABLE article
    ADD COLUMN search_vector tsvector
    GENERATED ALWAYS AS (
        setweight(to_tsvector('spanish', coalesce(title, '')), 'A') ||
        setweight(to_tsvector('spanish', coalesce(summary, '')), 'B') ||
        setweight(to_tsvector('spanish', coalesce(content_md, '')), 'C')
    ) STORED;

-- Indice GIN: la busqueda de texto completo sobre articulos es la consulta caliente del sitio.
CREATE INDEX idx_article_search ON article USING GIN (search_vector);
