-- ============================================================
-- V12 — «Acerca de»: niveles de encabezado; DevLog: entrada de S4
--
-- El renderizador baja un nivel los encabezados del Markdown (el titulo de la
-- pagina ya es el h1): «##» se convierte en h3 y la pagina se saltaba el h2.
-- Se corrige usando «#» en el contenido. No cambia el texto aprobado.
--
-- Formato y reglas de escritura del DevLog: docs/CONTENIDO.md §1.
-- Texto aprobado por el propietario antes de publicar.
-- ============================================================

UPDATE page
SET content_md = replace(replace(content_md, E'\n## Cómo trabajo\n', E'\n# Cómo trabajo\n'),
                         E'\n## Fuera del código\n', E'\n# Fuera del código\n'),
    updated_at = now()
WHERE slug = 'acerca-de';

INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S4', '2026-12-06',
        'Contar quién soy en la página del sitio',
        'La página «Acerca de» ya me presenta: quién soy, por qué construí el proyecto, cómo trabajo y qué hago fuera del código. El texto salió de una entrevista y lo ajusté con mis correcciones antes de publicarlo.',
        '- Respondí la entrevista por bloques; el agente ordenó las respuestas en un borrador, sin añadir nada que yo no hubiera dicho.
- Ajusté el borrador en dos rondas: cambié la frase sobre las áreas donde aplico la inteligencia artificial, quité la del libro de cabecera y añadí los juegos de mesa.
- Dejé un marcador de posición para la foto: una silueta neutra, no la de otra persona, hasta que encuentre la mía.
- Revisé las entradas anteriores del DevLog: se leen bien y las métricas que muestran están comprobadas.',
        '{"tests": 442}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
