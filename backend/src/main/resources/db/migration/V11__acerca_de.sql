-- ============================================================
-- V11 — Página «Acerca de»: texto definitivo
--
-- Resultado de la entrevista de S4 (guía en docs/CONTENIDO.md §2).
-- Texto aprobado por el propietario antes de publicar.
-- La imagen es un marcador de posición hasta que llegue la fotografía real.
-- ============================================================

UPDATE page
SET content_md = '![Retrato de Jesús David Steer Varela (fotografía pendiente)](/placeholder/foto-acerca.svg)

Soy Jesús David Steer Varela y escribo desde Cartagena de Indias, Colombia. Me especialicé en blockchain en la universidad y trabajé en ello en la última etapa de mi carrera laboral. Hoy mis esfuerzos se concentran en una sola cosa: aprender a orquestar el trabajo entre personas y agentes de inteligencia artificial para cumplir tareas concretas, en el desarrollo de software y en cualquier otra área donde tengan una aplicación posible o exitosa.

Tenía el dominio redesblockchain.com comprado y sin usar, y decidí darle un uso no comercial. El objetivo era demostrar lo que sé hacer más allá de blockchain: desarrollo con agentes de inteligencia artificial aplicado a tecnologías en las que no tenía experiencia profesional, como Java con Spring Boot, Hibernate y las demás que están en el repositorio.

## Cómo trabajo

- Me mantengo al día en comunidades de inteligencia artificial. Hago parte de Dynamus AI desde 2024 y de otras donde se comparten proyectos y conocimiento.
- Cuando no sé algo, no lo disimulo: lo aprendo en comunidades como Platzi, con creadores de contenido o con rutas de aprendizaje que armo con ayuda de agentes.
- Valoro a la gente muy cualificada y las buenas metodologías de equipo. Hoy prefiero equipos pequeños de alta responsabilidad: los grandes suelen sumar reuniones y burocracia que retrasan los productos.
- Lo que más disfruto de un proyecto es diseñar la solución, tanto a nivel de producto como de arquitectura del sistema.

## Fuera del código

Juego ajedrez, practico actividades al aire libre, yoga, meditación y mindfulness, y leo ciencia ficción: el universo de BattleTech y su franquicia MechWarrior. También disfruto de los juegos de mesa con amigos, como Catán y Carcassonne, y de cualquier otro juego divertido que propongan.',
    updated_at = now()
WHERE slug = 'acerca-de';
