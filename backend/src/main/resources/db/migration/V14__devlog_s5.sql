-- ============================================================
-- V14 — DevLog: entrada de S5
--
-- Formato y reglas de escritura del DevLog: docs/CONTENIDO.md §1.
-- El texto se publica con la aprobación del propietario.
-- ============================================================

INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S5', '2026-12-07',
        'Publicar el sitio y dejar la operación resuelta',
        'El sitio ya se sirve en www.redesblockchain.com detrás de Cloudflare. Antes de abrirlo endurecí las cabeceras y los límites de tasa, y dejé la copia de seguridad, la restauración probada y el rollback por imagen.',
        '- Conté las visitas por artículo y día sin guardar IP ni cookies, y añadí el formulario de contacto y el alta de newsletter, que se guardan en la base de datos.
- Endurecí el sitio antes de abrirlo: política de seguridad del contenido sin estilos ni scripts en línea, y límites de tasa por IP en el login, los formularios, las visitas y la búsqueda.
- Dejé la copia diaria de la base de datos y de las imágenes con pg_dump y cron, y probé la restauración en un PostgreSQL efímero: los recuentos coinciden.
- Probé el rollback: la imagen de la sesión anterior arrancó con el esquema ya migrado y volví a la nueva.
- Añadí el bloque del sitio al Caddy del servidor, que ya servía otros dominios, y comprobé las cabeceras desde fuera.
- La primera publicación salió con X-Frame-Options equivocado; lo detecté con curl y lo corregí reaplicando el bloque.',
        '{"tests": 563}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
