-- ============================================================
-- V6 — Identidad del panel y auditoria inmutable
-- ============================================================

-- Los dos roles del MVP (PRD B4). La tabla estaba vacia: sin esto nadie puede entrar.
INSERT INTO role (name) VALUES ('ADMIN'), ('EDITOR') ON CONFLICT (name) DO NOTHING;

-- El panel lista la auditoria de la mas reciente a la mas antigua; idx_audit_entity
-- solo cubre la busqueda por entidad, no el listado global.
CREATE INDEX idx_audit_created ON audit_log (created_at DESC);

-- ESTANDARES §5: audit_log y article_revision son inmutables para el rol de la aplicacion.
-- El rol de la aplicacion solo puede anadir (INSERT); la aplicacion nunca modifica ni borra
-- un rastro. Solo se aplica si el rol existe: en los tests la base es efimera y no lo tiene.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'rbc_app') THEN
        REVOKE UPDATE, DELETE ON audit_log, article_revision FROM rbc_app;
    END IF;
END $$;
