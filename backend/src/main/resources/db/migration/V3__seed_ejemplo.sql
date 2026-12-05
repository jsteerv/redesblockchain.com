-- ============================================================
-- V3 — Contenido de ejemplo del sitio
--
-- Generado por tools/seed_content.py: no editar a mano.
-- Todo se inserta con ON CONFLICT DO NOTHING: aplicarla dos veces no cambia nada.
-- ============================================================

-- Categorias y etiquetas
INSERT INTO category (name, slug) VALUES ('Protocolos', 'protocolos') ON CONFLICT (slug) DO NOTHING;
INSERT INTO category (name, slug) VALUES ('Regulación', 'regulacion') ON CONFLICT (slug) DO NOTHING;
INSERT INTO category (name, slug) VALUES ('Infraestructura', 'infraestructura') ON CONFLICT (slug) DO NOTHING;
INSERT INTO category (name, slug) VALUES ('Seguridad', 'seguridad') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('DeFi', 'defi') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Lending', 'lending') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Aave', 'aave') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Ethereum', 'ethereum') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Auditoría', 'auditoria') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Nodos', 'nodos') ON CONFLICT (slug) DO NOTHING;

-- Articulos
INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Aave: cómo un protocolo de lending mueve capital entre depósitos y préstamos', 'aave-como-un-protocolo-de-lending-mueve-capital-entre-depositos-y-prestamos', 'Cómo funciona el lending en DeFi: depósitos, préstamos, tasa de interés, colateral y liquidación, explicados sobre Aave.', '# Lending en DeFi

Un protocolo de lending como Aave recibe depósitos de quien busca rendimiento y los presta a quien acepta pagar interés. No hay intermediario: las reglas están en contratos desplegados en Ethereum y se ejecutan igual para todos.

## Cómo funciona

- **Depósito.** El usuario bloquea un activo en el contrato y recibe a cambio un saldo que rinde según la tasa del mercado.
- **Préstamo.** Otro usuario toma activos del fondo común dejando un colateral que suele valer más que la deuda.
- **Tasa de interés.** La fija la demanda: cuanto más se presta, más sube la tasa para quien pide y para quien deposita.
- **Liquidación.** Si el colateral baja y deja de cubrir la deuda, el protocolo permite a cualquiera liquidar la posición.

## Por qué importa

El riesgo no desaparece: se vuelve explícito y medible. La salud de una posición se expresa con un número (la relación entre deuda y colateral) y las reglas de liquidación son públicas.
', 'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'protocolos'),
        '2026-11-27 09:00:00+00:00', '2026-11-27 09:00:00+00:00', '2026-11-27 09:00:00+00:00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'aave-como-un-protocolo-de-lending-mueve-capital-entre-depositos-y-prestamos' AND t.slug IN ('defi', 'lending', 'aave', 'ethereum')
ON CONFLICT DO NOTHING;
INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Nodos y RPC: la infraestructura que sostiene una aplicación blockchain', 'nodos-y-rpc-la-infraestructura-que-sostiene-una-aplicacion-blockchain', 'Qué hay entre una aplicación y la cadena: nodos, proveedores de RPC y qué cambia al ejecutar tu propio nodo.', '# Nodos y RPC

Una aplicación no habla con la cadena directamente. Lee el estado y envía transacciones a través de un nodo, normalmente usando JSON-RPC. Ese nodo puede ser propio o de un proveedor externo.

## Qué aporta cada opción

- **Proveedor externo.** Se empieza en minutos y no hay que mantener nada, pero se depende de su disponibilidad y de sus límites de uso.
- **Nodo propio.** Se valida la cadena de forma independiente, se protege la privacidad de las consultas y no hay límites de cuota; a cambio, hay que operar y actualizar el nodo.

## La decisión

Para un prototipo, un proveedor externo es suficiente. Cuando la aplicación crece o maneja datos sensibles, ejecutar un nodo propio deja de ser un lujo.
', 'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'infraestructura'),
        '2026-11-24 09:00:00+00:00', '2026-11-24 09:00:00+00:00', '2026-11-24 09:00:00+00:00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'nodos-y-rpc-la-infraestructura-que-sostiene-una-aplicacion-blockchain' AND t.slug IN ('nodos', 'ethereum')
ON CONFLICT DO NOTHING;
INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Auditoría de contratos: qué revisar antes de desplegar', 'auditoria-de-contratos-que-revisar-antes-de-desplegar', 'Cuatro preguntas que conviene responder antes de desplegar un contrato: permisos, movimiento de fondos, errores y actualizaciones.', '# Auditoría de contratos

Antes de desplegar un contrato conviene responder cuatro preguntas: quién puede llamar cada función, cómo se mueven los fondos, qué ocurre ante un error y quién puede actualizarlo.

## Lista de comprobación

- **Permisos mínimos.** Que solo las cuentas necesarias puedan ejecutar las operaciones críticas.
- **Eventos.** Emitir un evento en cada cambio de estado relevante: es la forma de reconstruir qué pasó.
- **Pausa.** Un mecanismo de parada para incidentes, con criterios claros de activación.
- **Actualizaciones.** Si el contrato es actualizable, documentar quién puede hacerlo y con qué controles.

Una auditoría no garantiza que no haya errores: reduce la probabilidad de que los más evidentes lleguen a producción.
', 'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'seguridad'),
        '2026-11-21 09:00:00+00:00', '2026-11-21 09:00:00+00:00', '2026-11-21 09:00:00+00:00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'auditoria-de-contratos-que-revisar-antes-de-desplegar' AND t.slug IN ('auditoria', 'ethereum')
ON CONFLICT DO NOTHING;
INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Legislación y protocolos: qué esperar', 'legislacion-y-protocolos-que-esperar', 'La regulación financiera avanza más despacio que la tecnología; esa asimetría define el margen de operación de los protocolos.', '# Legislación y protocolos

La regulación avanza más despacio que la tecnología, y esa asimetría define el margen de operación de un protocolo de finanzas hasta que aparece su primera norma específica.

## Qué suele preguntarse primero

- ¿Quién custodia los fondos: el usuario o una entidad intermediaria?
- ¿El activo es un medio de pago, un valor o una utilidad?
- ¿Qué información se exige para prevenir el blanqueo de capitales?

Las respuestas cambian por jurisdicción y por tipo de protocolo, así que el diseño técnico y el marco legal se influyen mutuamente.
', 'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'regulacion'),
        '2026-11-18 09:00:00+00:00', '2026-11-18 09:00:00+00:00', '2026-11-18 09:00:00+00:00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'legislacion-y-protocolos-que-esperar' AND t.slug IN ('defi')
ON CONFLICT DO NOTHING;

-- Glosario
INSERT INTO glossary_term (term, slug, definition) VALUES ('DeFi', 'defi', 'Finanzas descentralizadas: protocolos que operan sobre una cadena pública sin intermediario.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('Contrato inteligente', 'contrato-inteligente', 'Código desplegado en una cadena que ejecuta lógica de forma determinista.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('Depósito', 'deposito', 'Activo bloqueado en un protocolo para generar rendimiento.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('Préstamo', 'prestamo', 'Activo tomado contra colateral, con interés y liquidación.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('Colateral', 'colateral', 'Garantía que respalda un préstamo y que se liquida si la posición deja de ser solvente.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('Liquidación', 'liquidacion', 'Proceso por el que se ejecuta la garantía de una posición insolvente.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('Nodo', 'nodo', 'Programa que guarda una copia de la cadena y responde a las consultas de las aplicaciones.') ON CONFLICT (slug) DO NOTHING;
INSERT INTO glossary_term (term, slug, definition) VALUES ('RPC', 'rpc', 'Remote Procedure Call: protocolo con el que una aplicación consulta el estado de la cadena y envía transacciones a un nodo.') ON CONFLICT (slug) DO NOTHING;

-- Pagina «Acerca de»: texto provisional hasta la entrevista de S4
INSERT INTO page (title, slug, content_md, status, published_at, updated_at)
VALUES ('Acerca de', 'acerca-de', '> **Texto provisional.** Esta página se completará en una próxima sesión.

Aquí voy a contar quién soy, por qué construí este proyecto y cómo trabajo. Hasta entonces, el [DevLog](/devlog) recoge lo que he ido haciendo sesión a sesión.
', 'PUBLICADO', '2026-12-05 00:00:00+00', '2026-12-05 00:00:00+00')
ON CONFLICT (slug) DO NOTHING;

-- DevLog: entrada de S0 (docs/CONTENIDO.md §1)
INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)
VALUES ('S0', '2026-12-05', 'Dejar el esqueleto corriendo en el VPS',
        'La aplicación ya corre en el VPS con su propia base de datos, y el CI publica la imagen en cada cambio. El servidor ya tenía Caddy, PostgreSQL y Docker: el proyecto se adaptó a ellos en lugar de instalar nada.',
        '- Leí la base de conocimiento del servidor antes de proponer nada: evitó instalar cosas que ya estaban.
- Creé la base de datos y dos roles, uno para la aplicación y otro para las migraciones, en el PostgreSQL del host.
- Levanté la aplicación con Docker Compose y comprobé que el endpoint de salud respondiera `UP`.
- Dejé el CI en verde: 8 tests, incluidas las reglas de arquitectura y un test de integración sobre PostgreSQL real.
- El primer arranque falló porque la red `bridge` de Docker no admite los alias de Compose; lo resolví publicando la app solo en loopback.
- Elegí el puerto 8090 porque el 8080 ya lo ocupaba otro servicio.',
        '{"tests": 8}'::jsonb, 'PUBLICADO')
ON CONFLICT (session_code) DO NOTHING;
