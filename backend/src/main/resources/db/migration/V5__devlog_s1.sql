-- ============================================================
-- V5 — DevLog: entrada de S1
--
-- Formato y reglas de escritura: docs/CONTENIDO.md §1.
-- Texto aprobado por el propietario antes de publicar.
-- ============================================================

INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S1', '2026-12-05',
        'Convertir el esqueleto en un sitio que se puede leer',
        'El sitio ya se ve en el navegador con artículos de ejemplo, glosario, búsqueda y las dos páginas de presentación. El contenido de ejemplo se genera con Python y se aplica como una migración más.',
        '- Generé el contenido de ejemplo con un script de Python que escribe una migración de Flyway, para que aplicarla sea un paso más del arranque.
- Construí los módulos de contenido, taxonomía, medios, DevLog, glosario y búsqueda con las cuatro capas; ArchUnit comprueba las fronteras.
- La búsqueda usa SQL nativo sobre el índice GIN. El stemmer español no emparejaba «liquidacion» con «liquidación»; normalicé las tildes antes de indexar y de consultar.
- Un test detectó que los enlaces `javascript:` del Markdown llegaban a la vista sin filtrar; el renderizador ahora solo admite http, https, mailto y enlaces relativos.
- Al lanzar los tests sin indicar el servicio, Compose detuvo el contenedor de producción durante unos minutos; lo restauré y dejé el comando correcto documentado.
- Monté las vistas en Thymeleaf con el menú de cuatro enlaces, metadatos, Open Graph, sitemap y robots.txt.',
        '{"tests": 68}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
