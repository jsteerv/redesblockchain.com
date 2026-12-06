-- ============================================================
-- V10 — DevLog: entrada de S3
--
-- Formato y reglas de escritura: docs/CONTENIDO.md §1.
-- Texto aprobado por el propietario antes de publicar.
-- ============================================================

INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S3', '2026-12-06',
        'Convertir la API en un panel usable y añadir el dominio financiero',
        'El panel ya se usa en el navegador: entro, creo un artículo, lo publico y lo archivo. Por debajo, cada cambio de estado deja un evento en la misma transacción, y el módulo de ahorro calcula préstamos y colateral.',
        '- Definí el flujo editorial en el dominio: borrador, publicado y archivado, con `desarchivar` de vuelta a borrador. Cada cambio guarda una revisión.
- Añadí el outbox: el evento se guarda en la misma transacción que el cambio y un dispatcher lo entrega en proceso, con tope de tres intentos.
- Construí el módulo de ahorro: depósitos, préstamos con amortización francesa, colateral con factor de salud y liquidación.
- Reescribí el panel en React contra la API real: listado con filtros, editor con vista previa del servidor, medios y dashboard, con 21 tests.
- El panel no guardaba nada: Spring Security 6 descartaba el token CSRF que la SPA envía en la cabecera. Los tests no lo veían porque `with(csrf())` lo sustituye; lo corregí con un manejador propio.
- Comprobé el hito de extremo a extremo: artículo creado en el panel, publicado, visible en el sitio y archivado.',
        '{"tests": 439}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
