-- ============================================================
-- V18 — DevLog: entrada de S6
--
-- Formato y reglas de escritura del DevLog: docs/CONTENIDO.md §1.
-- El texto se publica con la aprobación del propietario.
-- ============================================================

INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S6', '2026-12-07',
        'Darle al sitio su identidad y su propio contenido',
        'El sitio y el panel ya tienen la identidad definitiva: fondo oscuro, cian neón y ámbar, con el eslogan «La red, explicada nodo a nodo». Los cuatro artículos de ejemplo quedaron archivados y se publicaron seis propios; el glosario pasó de ocho a cuarenta términos.',
        '- Reescribí las hojas de estilos del sitio y del panel con los mismos colores y cuatro fuentes autoalojadas: el sitio no depende de ningún CDN.
- Elegí una identidad solo oscura y la revisé página a página en escritorio y en móvil; la rejilla de la portada se apaga con «reducir movimiento».
- Escribí seis artículos sobre bloques, consenso, capas 2, llaves, stablecoins y MiCA, sin cifras que cambien con el tiempo. Los cuatro seeds quedaron archivados.
- Al recargar el panel, la portada y «Comunidad» devolvían 404: el servidor no las tenía como rutas de la SPA. Lo corregí y lo cubrí con un test.
- Amplié el glosario a 40 términos y los agrupé por inicial, con un índice de letras.
- Dejé el README con el diagrama de la arquitectura y un índice de las dieciséis decisiones.',
        '{"tests": 568}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
