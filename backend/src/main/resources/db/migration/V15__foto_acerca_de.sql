-- ============================================================
-- V15 — «Acerca de»: la fotografía de presentación
--
-- La foto se subió por el panel a la base de datos de producción (media_asset). La
-- migración toma de ahí su clave: en una instalación nueva, donde la foto no esté
-- subida, el marcador de posición se queda como está.
--
-- Texto alternativo y formato de la imagen: los aprueba el propietario.
-- ============================================================

UPDATE page
SET content_md = replace(content_md,
        '![Retrato de Jesús David Steer Varela (fotografía pendiente)](/placeholder/foto-acerca.svg)',
        '![Yo meditando sobre una mano gigante, con el paisaje de fondo](' ||
            COALESCE((SELECT '/img/' || storage_key
                      FROM media_asset
                      WHERE filename = 'DSC_1949-1.JPG'
                      ORDER BY id DESC
                      LIMIT 1),
                     '/placeholder/foto-acerca.svg') || ')'),
    updated_at = now()
WHERE slug = 'acerca-de'
  AND content_md LIKE '%/placeholder/foto-acerca.svg%';
