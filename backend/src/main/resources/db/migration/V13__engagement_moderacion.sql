-- V13 · Moderacion de los mensajes de contacto y estado de las altas de newsletter.
--
-- Solo añade columnas y cambia un valor por defecto: la imagen anterior a esta version
-- sigue arrancando con este esquema. El rollback de S5 vuelve a la imagen de S4, y por
-- eso la migracion no quita ni renombra nada.

ALTER TABLE contact_message ADD COLUMN read_at TIMESTAMPTZ;
ALTER TABLE contact_message ADD COLUMN archived_at TIMESTAMPTZ;

-- Sin correo saliente no hay confirmacion pendiente: el alta queda activa.
ALTER TABLE subscriber ALTER COLUMN status SET DEFAULT 'ACTIVO';

-- Bandeja del panel: los mensajes sin archivar, del mas reciente al mas antiguo.
-- Consulta: SELECT ... FROM contact_message WHERE archived_at IS NULL ORDER BY created_at DESC.
CREATE INDEX idx_contact_inbox ON contact_message (created_at DESC) WHERE archived_at IS NULL;
