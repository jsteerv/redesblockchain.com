# ADR 0002 — Un solo contenedor de aplicación, sobre el servidor que ya existe

**Estado:** aceptada · **Fecha:** 2026-12-03

## Contexto

El proyecto se despliega en un VPS que **ya está en producción**, con servicios
que funcionan (Caddy como proxy inverso, PostgreSQL, Docker) y una base de
conocimiento propia en `/home/phantom/Sync/KB`. El proyecto es efímero: el
contenido del sitio se reescribirá en los próximos meses.

Reglas fijadas por el propietario: no instalar nada nuevo, usar solo lo
necesario que ya existe, nunca modificar lo que ya funciona y no registrar nada
en la KB.

## Decisión

- **Un único contenedor `app`** (Spring Boot + la SPA compilada dentro). Se
  construye con el Dockerfile multi-etapa del backend (etapa Node para el
  frontend, etapa Maven para el backend, etapa JRE para el runtime) y corre con
  un límite de memoria de 768 MB.
- **Caddy:** el del host. `infra/Caddyfile` es un *fragmento* de sitio para
  añadir a su configuración; el archivo existente no se sobrescribe y la recarga
  del servicio la autoriza el propietario. La aplicación se enruta a
  `127.0.0.1:8080` (publicada solo en loopback, inaccesible desde fuera).
- **PostgreSQL:** el del host. El proyecto crea su base (`redesblockchain`) y
  sus dos roles, pero no toca el servicio ni sus demás bases de datos.
- **Sin broker de mensajería:** la asincronía del MVP se resuelve con el patrón
  **outbox transaccional sobre PostgreSQL** (`outbox_event` + dispatcher
  programado). Se eliminaron la dependencia `spring-boot-starter-amqp` y el
  servicio RabbitMQ del compose.
- **Docker Compose** queda con dos servicios: `app` y `db` (perfil `local`,
  solo para desarrollo).

## Alternativas consideradas

- **Caddy en contenedor propio:** evita tocar la configuración del host, pero
  compite por los puertos 80/443 y duplica un servicio que ya funciona.
- **RabbitMQ en contenedor:** cubre la mensajería, pero es una dependencia
  nueva en un servidor donde no se instala nada.
- **Nginx o un servidor de estáticos aparte para la SPA:** un contenedor más y
  configuración de proxy adicional, sin ventaja a este tamaño.
- **H2 en memoria:** no refleja el motor real ni el SQL de PostgreSQL
  (índices GIN, `tsvector`).

## Consecuencias

- Un solo `docker compose up -d --build` levanta la aplicación.
- La SPA y la API comparten origen: sin CORS.
- El despliegue no deja nada instalado en el host: solo un contenedor, un
  volumen y un par de objetos de base de datos.
- La asincronía es "at-least-once" sobre una tabla, suficiente para el MVP;
  un broker quedaría para una versión posterior, si el sitio lo necesita.
