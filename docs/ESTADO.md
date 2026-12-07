# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-06
- **Sesión actual:** S5 en curso
- **Hito:** M3 (sesión S5)
- **Repositorio:** <https://github.com/jsteerv/redesblockchain.com> (público)
- **Rama:** `chore/operacion` (bloque 3 de S5, apilada sobre `feat/engagement` y `chore/hardening`) sobre `main` — S4 integrada (PR #25, #26 y #27) y desplegada el 2026-12-06; CI en verde
- **Plan:** siete sesiones, S0–S6 (`docs/SESIONES.md`)

## Hecho

- [x] Esqueleto del repositorio publicado (backend Spring Boot, frontend React+TS, tools Python, `infra/Caddyfile`, `docker-compose.yml`, CI, ADRs, docs).
- [x] Documentos de producto en `docs/`: PRD, ESTANDARES, CONTEXTO_TECNICO, COBERTURA_REQUISITOS, PROMPT_INICIAL.
- [x] Plan de sesiones y persistencia de contexto: `CLAUDE.md`, `docs/SESIONES.md`, `docs/PROMPTS_SESIONES.md`, `docs/ESTADO.md`, `docs/BITACORA.md`.
- [x] **Dos páginas de presentación definidas:** `docs/CONTENIDO.md` (formato del DevLog, reglas de escritura y guía de la entrevista del «Acerca de») + migración `V2__devlog.sql`.
- [x] `.gitattributes` con `* text=auto eol=lf` (LF en el repo; el despliegue es Linux).
- [x] `.dockerignore` (contexto de build mínimo; sin `.git`, `node_modules` ni `target`).
- [x] **CI en verde en `main`:** backend (compila + tests, incluidas las reglas de ArchUnit y los tests de integración), frontend (tests de Vitest y build) e **imagen Docker publicada en GHCR** (con tag `latest` y por SHA).
- [x] `docker-compose.vps.yml`: override para desplegar en el VPS con la imagen ya construida, sin compilar en el servidor.
- [x] Repositorio clonado en el VPS: `~/Webs/redesblockchain.com` (host `timberwolf`).
- [x] **S0 · Cimientos (M0):**
  - Preflight del VPS en `docs/PREFLIGHT.md` (sanitizado) y resumen de la KB en `CLAUDE.md` §9.
  - Versiones actualizadas: Spring Boot 3.5.16, React 19.3.1, Vite 8.4.1 (`docs/adr/0003-versiones-vigentes.md`).
  - Base `redesblockchain` y roles `rbc_app` / `rbc_migrator` creados en el PostgreSQL del host; migraciones V1 y V2 aplicadas.
  - Aplicación corriendo en el VPS: contenedor `rbc-app`, red `bridge`, `127.0.0.1:8090`. `/actuator/health` → `UP`, contenedor `healthy`.
  - Ajustes de despliegue en `docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md`.
  - PR #1 (versiones), #2 (documentación), #3 (puerto y red) y #4 (salud pública) integrados.
- [x] **S1 · Contenido, lectura pública y páginas de presentación (M1):**
  - Módulos `content` (artículos y páginas), `taxonomy`, `media`, `devlog`, `glossary` y `search`, con las cuatro capas.
  - Migraciones V3 (contenido de ejemplo generado por `tools/seed_content.py`), V4 (búsqueda sin tildes) y V5 (entrada S1 del DevLog).
  - Sitio público en Thymeleaf: portada, listado paginado, artículo, páginas, glosario, DevLog, búsqueda, `sitemap.xml`, `robots.txt`, metadatos y Open Graph. Menú Artículos · Glosario · DevLog · Acerca de.
  - 68 tests en verde; siete reglas de ArchUnit.
  - Perfil `test` en `docker-compose.yml` para ejecutar la suite en un contenedor (el host no tiene Maven).
  - PR #8 integrado y desplegado en el VPS, con copia de seguridad previa de la base del proyecto.

- [x] DNS del dominio en Cloudflare: `www` y la raíz apuntan al VPS. Lo hizo el propietario; comprobado el 2026-12-05 con resolvers públicos.

- [x] **S2 · Identidad y API del panel (M2a):**
  - Módulo `users`: sesión con cookie `RBCSESSION` (HttpOnly, SameSite=Lax, Secure), CSRF, bcrypt con coste 12, roles ADMIN y EDITOR. Bloqueo de la cuenta 15 minutos tras 5 fallos y límite de tasa por IP (10 fallos por minuto → 429). El ADMIN inicial se crea al arrancar con `ADMIN_EMAIL` y `ADMIN_PASSWORD`.
  - API `/api/v1` para artículos, páginas, taxonomías, medios (solo lectura) y entradas del DevLog, con DTO, validación, errores RFC 7807 y paginación. La autorización se comprueba por ruta y con `@PreAuthorize` en cada controlador.
  - Auditoría de acciones en `shared/audit`, en la misma transacción que la acción. La migración V6 siembra los roles y revoca `UPDATE` y `DELETE` al rol de la aplicación sobre `audit_log` y `article_revision`.
  - Contrato OpenAPI en `/api/v1/openapi`, publicado como artefacto `openapi` del CI.
  - Páginas provisionales `/admin/login` y `/admin` hasta que llegue la SPA de S3.
  - 247 tests en verde: 7 reglas de ArchUnit, 192 de integración con Testcontainers y MockMvc, 48 unitarios. La entrada del DevLog registra 244, el recuento en el momento de aprobarla.
  - Desplegado en el VPS el 2026-12-06 (PR #13, #14 y #15): migraciones V6 y V7 aplicadas, `REVOKE` comprobado, ADMIN creado, revisión visual sin hallazgos y login comprobado en el navegador por el propietario.
  - Decisiones en `docs/adr/0005-identidad-y-api-del-panel.md`.
  - Entrada del DevLog de S2 (`V7__devlog_s2.sql`), publicada con la aprobación del propietario.
- [x] **S3 · Panel en React y dominio financiero (M2b):**
  - Flujo editorial: transiciones validadas en el dominio, `desarchivar`, artículo archivado congelado y una revisión por cada creación o edición. `V8__flujo_editorial_y_outbox.sql`.
  - Módulo `outbox`: evento en la misma transacción que el cambio, dispatcher programado con tope de tres intentos y `GET /api/v1/outbox` (ADMIN).
  - Módulo `savings`: depósitos, préstamos con amortización francesa, colateral con factor de salud y liquidación; API `/api/v1/savings` (ADMIN). `V9__savings_prestamos_y_colateral.sql`.
  - Subida de imágenes y servicio público en `/img/{clave}`.
  - SPA del panel (login, listado con filtros, editor con vista previa del servidor, medios y dashboard) con 21 tests de Vitest. Las páginas provisionales de `/admin` se sustituyen por la SPA.
  - pnpm como gestor del frontend (`pnpm-lock.yaml`; ADR 0010).
  - 439 tests de backend en verde.
  - PR #17–#23 integrados. Desplegado el 2026-12-06: copia de seguridad previa, V8 y V9 aplicadas y revisión visual sin hallazgos.
  - **Hito comprobado:** artículo creado en el panel, publicado, visible en el sitio y archivado. El artículo de prueba sigue archivado.
  - Decisiones en `docs/adr/0006` a `0010`.
- [x] **S4 · Entrevista y página «Acerca de» (M2.5):**
  - Entrevista por bloques siguiendo `docs/CONTENIDO.md` §2; borrador de 283 palabras revisado con el propietario en dos rondas.
  - `V10__devlog_s3.sql`: entrada del DevLog de S3, aprobada y publicada.
  - `V11__acerca_de.sql`: texto definitivo de «Acerca de», con un marcador de posición para la fotografía. La primera imagen de una página fija se muestra como retrato circular.
  - Revisión del DevLog acumulado (S0–S2): entradas legibles, dentro del límite de longitud y con las métricas comprobadas.
  - 442 tests de backend en verde.
  - PR #25 integrado. Desplegado el 2026-12-06: copia de seguridad previa, V10 y V11 aplicadas. Revisión visual sin hallazgos, salvo el nivel de los encabezados de «Acerca de», corregido en V12. PR #26 integrado y desplegado: V12 aplicada y auditoría de accesibilidad sin infracciones en «Acerca de» y en el DevLog.

## En curso

- **EN CURSO (S5, bloque 4):** despliegue y publicación. Los bloques 1 a 3 están en los PR #28, #29 y #30 (apilados, en ese orden), con el CI en verde. La primera copia de seguridad y la prueba de restauración se hicieron en el VPS el 2026-12-07, y la copia diaria está programada a las 03:00.
- **Pendiente del bloque 4:** merge de los PR (lo hace el propietario), despliegue de la imagen nueva en `127.0.0.1:8090`, revisión visual interna, prueba de rollback y publicación en `www` con autorización explícita.

## Pendiente

- [ ] **S5** — Cloudflare: el DNS está en Cloudflare con el proxy activo (comprobado el 2026-12-06) y el propietario puso el modo SSL/TLS Full (strict). Queda el bloque de Caddy del host, que se prepara en S5.
- [ ] Contraseña del ADMIN: el propietario la considera pública para probar la aplicación. **Decisión del 2026-12-07: el panel se publica en `www` con la contraseña actual**; el propietario la cambiará cuando quiera desde el panel. Riesgo asumido: quien la conozca puede entrar como ADMIN hasta que se cambie.
- [ ] **Fotografía de «Acerca de»:** el marcador de posición se sustituye por la foto del propietario cuando la envíe (subida por el panel y edición de la página).
- [ ] Aviso de Flyway: PostgreSQL 18 es más nuevo que la versión de Flyway que gestiona Spring Boot 3.5.16. Las migraciones se aplican sin error; se vigila.

## Bloqueos pendientes de decisión del propietario

- **Ninguno para S5.**
- **S5 (no bloquea S4):** el DNS ya está en Cloudflare con el proxy activo (comprobado el 2026-12-06) y el propietario puso el modo SSL/TLS Full (strict). Queda el bloque de Caddy del host.

## Decisiones ya tomadas que no se re-litigan

- Sin broker de mensajería: patrón **outbox** sobre PostgreSQL. Hay un Redis en el host; no se usa.
- Sin segundo proxy: se usa el **Caddy del host**; `infra/Caddyfile` es un fragmento para añadir.
- Sin staging, sin correo saliente, sin extras opcionales, sin Lombok.
- Autonomía total solo después de cerrar M0, y confinada a Docker.
- La KB es de solo lectura y el proyecto no se registra en ella.
- Despliegue en el VPS: imagen de GHCR, puerto `127.0.0.1:8090`, red `bridge` de Docker.
- **S0 (2026-12-05):** Spring Boot 3.5.16; frontend a React 19 + Vite 8; `docs/PREFLIGHT.md` publicado sanitizado; el merge a `main` lo hace el propietario (el agente abre los PR y sube las ramas).
- **S1 (2026-12-05):** seeds por Flyway generados con Python; búsqueda sin tildes con `lower()` y `translate()` (sin la extensión `unaccent`); las rutas GET que no existen devuelven 404; Markdown con `commonmark-java`; `/devlog` y `/acerca-de` son rutas de primer nivel.
- **S1 (2026-12-05):** en el VPS la suite se ejecuta en un contenedor del perfil `test`, y el nombre del servicio es obligatorio en el comando.
- **S1 (2026-12-05):** toda sesión que toque el sitio público termina con la skill `verificar-sitio` (revisión visual con agent-browser); es un paso del ritual de cierre.
- **S2 (2026-12-06):** la entidad de auditoría es inmutable para Hibernate (`@Immutable`): la auditoría es solo de inserción; el servicio `test` de Compose copia el código a un directorio nuevo en cada ejecución.
- **S2 (2026-12-06):** el propietario decide conservar la contraseña actual del ADMIN; no se cambia por la API.
- **S2 (2026-12-05):** login por formulario con páginas provisionales hasta la SPA; límite de tasa por IP en memoria y bloqueo por cuenta en la base de datos; el ADMIN inicial viene del entorno; los DTO de entrada viven en `application` con Jakarta Validation; RFC 7807 también para 401, 403, CSRF y rutas inexistentes; los artículos se archivan, no se borran; la versión del artículo viaja en el cuerpo del PUT; medios solo lectura hasta S3.
- **S3 (2026-12-06):** el flujo editorial es BORRADOR → PUBLICADO → ARCHIVADO con `desarchivar`; un artículo archivado no se edita; una revisión por cada creación o edición, sin restaurar versiones.
- **S3 (2026-12-06):** outbox sobre PostgreSQL con entrega en proceso «al menos una vez» y tope de tres intentos; el único manejador es el registro estructurado.
- **S3 (2026-12-06):** la vista previa del editor la renderiza el servidor; el dashboard no muestra visitas (`page_view` está vacía); el formato de las imágenes se deduce del contenido.
- **S3 (2026-12-06):** el login fallido responde 401 o 423 a la SPA; `ManejadorCsrfSpa` acepta el token real de la cookie en la cabecera.
- **S3 (2026-12-06):** pnpm como gestor de paquetes del frontend; los tests del frontend solo se ejecutan en el CI.
- **S4 (2026-12-06):** la foto de «Acerca de» es un marcador de posición hasta que el propietario envíe la suya; no se usa la foto de otra persona. El texto de la página no menciona la empresa ni la vacante.

## Primera acción de la próxima sesión

Arrancar **S5**: pegar el prompt de S5 de `docs/PROMPTS_SESIONES.md`. La aplicación corre en el VPS (`127.0.0.1:8090`) con el sitio público y el panel desplegados, y la base migrada hasta V12. Queda pendiente la fotografía real de «Acerca de» si el propietario ya la ha enviado.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Host `timberwolf`, usuario `phantom`. Entorno de producción con servicios existentes |
| Carpeta del proyecto | `~/Webs/redesblockchain.com` |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | 18.3 en el host, puerto 5432. Base `redesblockchain` (propiedad de `rbc_migrator`), migraciones V1–V12 aplicadas. `rbc_app` solo tiene `SELECT` e `INSERT` sobre `audit_log` y `article_revision` |
| Caddy | 2.11.2 en el host; sirve otros dominios; no hay bloque del proyecto |
| Docker | 29.4.2 + Compose v5.1.3. Contenedor `rbc-app` con la imagen de GHCR (`latest`) |
| Redis | 7 en el host (la KB lo llama broker). **No se usa** |
| Puerto de la app | `127.0.0.1:8090` (el 8080 del host está ocupado por otro servicio) |
| Tests en el VPS | Backend: `docker compose --profile test up test --abort-on-container-exit --exit-code-from test`. El host no tiene Maven; el nombre del servicio es obligatorio. Frontend: `pnpm install && pnpm test && pnpm run build`; el host tiene pnpm, no npm, y en el VPS solo se compila dentro de la imagen |
| Copia de seguridad | `tools/backup.sh` (base de datos y volumen de medios) en `~/rbc-backups`, permisos 700, retención de 14 copias. Programada en cron a las 03:00. Primera copia: `rbc-redesblockchain-20261207-0123.dump`; restauración probada el 2026-12-07 con `tools/verificar_restauracion.sh` |
| Dominio | `www.redesblockchain.com` — DNS en Cloudflare con el proxy activo (comprobado el 2026-12-06 con resolvers públicos); el modo SSL/TLS Full (strict) lo puso el propietario. El resolver del VPS devuelve datos antiguos (caché) |
| GitHub | Remoto por SSH (`github-jsteerv`). `gh` tiene guardada la cuenta `jsteerv`: se usa con `env -u GITHUB_TOKEN gh …`, porque la variable `GITHUB_TOKEN` es de otra cuenta |
| Archivo local | `docs/PREFLIGHT.local.md` (ignorado por git): versión detallada del preflight. **No se sube** |
