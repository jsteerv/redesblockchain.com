-- ============================================================
-- V8 — Flujo editorial con revisiones y outbox transaccional (S3)
-- ============================================================

-- El dispatcher necesita saber cuando entrego cada evento y por que fallo el ultimo
-- intento. Sin estas dos columnas, un evento FALLIDO no se puede diagnosticar.
ALTER TABLE outbox_event
    ADD COLUMN published_at TIMESTAMPTZ,
    ADD COLUMN last_error    TEXT;

-- El estado solo puede ser uno de los tres que conoce el dispatcher: cualquier otro valor
-- dejaria el evento fuera de la consulta de pendientes sin que nadie lo notara.
ALTER TABLE outbox_event
    ADD CONSTRAINT outbox_status_chk CHECK (status IN ('PENDIENTE', 'PUBLICADO', 'FALLIDO'));

-- V1 creo estos dos indices sin indicar que consulta optimizan (ESTANDARES §5).
COMMENT ON INDEX idx_outbox_status IS
    'Optimiza la consulta del dispatcher: eventos PENDIENTES en orden de creacion.';
COMMENT ON INDEX idx_revision_article IS
    'Optimiza el listado de revisiones de un articulo, de la mas reciente a la mas antigua.';
