-- ============================================================
-- V19 — «Acerca de»: se simplifica la frase sobre el foco actual
--
-- La frase original (V11) se acorta para que el lector llegue antes a lo
-- importante: orquestar agentes de inteligencia artificial para cumplir
-- tareas concretas. Se retiran los elementos que desviaban la atención
-- («el trabajo entre personas y», «una sola cosa», «posible o»).
--
-- El cambio es un reemplazo de texto: si la frase original ya no está
-- (por ejemplo, porque se editó desde el panel), la migración no hace nada.
-- ============================================================

UPDATE page
SET content_md = replace(content_md,
        'Hoy mis esfuerzos se concentran en una sola cosa: aprender a orquestar el trabajo entre personas y agentes de inteligencia artificial para cumplir tareas concretas, en el desarrollo de software y en cualquier otra área donde tengan una aplicación posible o exitosa.',
        'Hoy mis esfuerzos se concentran en aprender a orquestar agentes de inteligencia artificial para cumplir tareas concretas, en el desarrollo de software y en cualquier otra área donde funcionen.'),
    updated_at = now()
WHERE slug = 'acerca-de'
  AND content_md LIKE '%Hoy mis esfuerzos se concentran en una sola cosa%';
