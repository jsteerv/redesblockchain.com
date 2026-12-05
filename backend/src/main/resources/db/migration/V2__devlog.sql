-- ============================================================
-- V2 — DevLog: registro publico de la construccion del proyecto
--
-- Una entrada por sesion de trabajo. Es contenido de presentacion:
-- lo escribe el agente al cerrar cada sesion (ver docs/CONTENIDO.md).
-- ============================================================

CREATE TABLE devlog_entry (
    id            BIGSERIAL PRIMARY KEY,
    -- Codigo de la sesion: S0, S1, S2... Unico, para no duplicar entradas.
    session_code  VARCHAR(10)  NOT NULL UNIQUE,
    -- Fecha real en que se ejecuto la sesion (no la de publicacion).
    executed_on   DATE         NOT NULL,
    title         VARCHAR(160) NOT NULL,
    summary       VARCHAR(400) NOT NULL,
    -- Pasos realizados, en Markdown: de 3 a 6 vinetas concisas.
    steps_md      TEXT         NOT NULL,
    -- Chips opcionales de metricas (tests, cobertura, commits). Solo lo medido.
    metrics       JSONB,
    status        VARCHAR(20)  NOT NULL DEFAULT 'BORRADOR',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT devlog_status_chk CHECK (status IN ('BORRADOR', 'PUBLICADO'))
);

-- Indice parcial: la pagina del DevLog lista las publicadas de la mas reciente
-- a la mas antigua, y los borradores no deben penalizar esa consulta.
CREATE INDEX idx_devlog_published ON devlog_entry (executed_on DESC) WHERE status = 'PUBLICADO';
