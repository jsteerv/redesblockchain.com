-- ============================================================
-- V4 — Busqueda insensible a las tildes
--
-- El stemmer espanol de PostgreSQL no trata igual una palabra con tilde y sin tilde:
--   to_tsvector('spanish', 'liquidación') -> 'liquid'
--   to_tsvector('spanish', 'liquidacion') -> 'liquidacion'
-- Con la expresion de V1, quien busca "liquidacion" no encuentra "liquidación".
--
-- Se normalizan las tildes antes de indexar y antes de consultar con la funcion
-- rbc_sin_tildes, que solo usa lower() y translate() (integradas e inmutables).
-- Se descarta la extension unaccent a proposito: el proyecto no depende de que el
-- servidor compartido la tenga instalada.
-- ============================================================

CREATE OR REPLACE FUNCTION rbc_sin_tildes(texto text) RETURNS text
    LANGUAGE sql IMMUTABLE PARALLEL SAFE STRICT
    AS $$ SELECT translate(lower(texto), 'áéíóúüñ', 'aeiouun'); $$;

-- La columna generada se elimina y se vuelve a crear con la nueva expresion: en
-- PostgreSQL 16 no se puede cambiar la expresion de una columna generada
-- (ALTER COLUMN ... SET EXPRESSION llega en la 17). Solo contiene datos derivados.
DROP INDEX idx_article_search;
ALTER TABLE article DROP COLUMN search_vector;
ALTER TABLE article ADD COLUMN search_vector tsvector
    GENERATED ALWAYS AS (
        setweight(to_tsvector('spanish', rbc_sin_tildes(coalesce(title, ''))), 'A') ||
        setweight(to_tsvector('spanish', rbc_sin_tildes(coalesce(summary, ''))), 'B') ||
        setweight(to_tsvector('spanish', rbc_sin_tildes(coalesce(content_md, ''))), 'C')
    ) STORED;

-- Indice GIN: la busqueda de texto completo sobre articulos es la consulta caliente del sitio.
CREATE INDEX idx_article_search ON article USING GIN (search_vector);
