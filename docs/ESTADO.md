# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-06
- **Sesión actual:** S3 en curso
- **Hito:** M2b (sesión S3)
- **Repositorio:** <https://github.com/jsteerv/redesblockchain.com> (público)
- **Rama:** `main` — S3 integrada (PR #17–#20 y #21) y desplegada el 2026-12-06. Abiertos: PR #22 (pnpm) y PR #23 (token CSRF de la SPA)
- **Plan:** siete sesiones, S0–S6 (`docs/SESIONES.md`)

## Hecho

- [x] Esqueleto del repositorio publicado (backend Spring Boot, frontend React+TS, tools Python, `infra/Caddyfile`, `docker-compose.yml`, CI, ADRs, docs).
- [x] Documentos de producto en `docs/`: PRD, ESTANDARES, CONTEXTO_TECNICO, COBERTURA_REQUISITOS, PROMPT_INICIAL.
- [x] Plan de sesiones y persistencia de contexto: `CLAUDE.md`, `docs/SESIONES.md`, `docs/PROMPTS_SESIONES.md`, `docs/ESTADO.md`, `docs/BITACORA.md`.
- [x] **Dos páginas de presentación definidas:** `docs/CONTENIDO.md` (formato del DevLog, reglas de escritura y guía de la entrevista del «Acerca de») + migración `V2__devlog.sql`.
- [x] `.gitattributes` con `* text=auto eol=lf` (LF en el repo; el despliegue es Linux).
- [x] `.dockerignore` (contexto de build mínimo; sin `.git`, `node_modules` ni `target`).
- [x] **CI en verde en `main`:** backend (compila + tests, incluidas las reglas de ArchUnit y los tests de integración), frontend (build) e **imagen Docker publicada en GHCR** (con tag `latest` y por SHA).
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

## En curso

- **EN CURSO (S3, bloque 5):** desplegado en el VPS: copia de seguridad previa, migraciones V8 y V9 aplicadas, contenedor `healthy` y sitio público verificado con `verificar-sitio` (12 capturas, sin errores de consola, cero infracciones de accesibilidad). El PR #21 (bucle de redirección en `/admin/login`) está integrado y desplegado; la página de login de la SPA carga y se ve bien en escritorio, móvil y modo oscuro.
- **PR #23 abierto:** el login real desde la SPA falla con 403 `CSRF_INVALID`. El manejador por defecto de Spring Security 6 solo acepta el token enmascarado y descarta el valor real de la cookie que la SPA envía en la cabecera; el atajo `with(csrf())` de los tests no pasa por la cookie. `ManejadorCsrfSpa` lo resuelve; `CsrfSpaTest` y `ManejadorCsrfSpaTest` lo cubren. 439 tests en verde. CI en verde. **Pendiente:** merge del propietario, redespliegue y demostración del hito.
- **PR #22 abierto (pnpm):** frontend, backend y compose en verde; el job de la imagen Docker falló por un 429 de Maven Central al descargar el POM padre de Spring Boot. Pendiente de reintentar el job y del merge del propietario.
- **Demostración del hito:** el agente entra en el panel con las credenciales que facilite el propietario, crea y publica un artículo y lo comprueba en el sitio público.

## Pendiente

- [ ] **S3** — Panel en React + dominio financiero. La subida de medios y las páginas provisionales de `/admin` se sustituyen entonces.
- [ ] Cloudflare: el DNS ya está en Cloudflare y `www` y la raíz apuntan al VPS (comprobado el 2026-12-05). **Faltan el proxy (nube naranja) y el modo SSL/TLS Full (strict); lo hace el propietario.**
- [ ] **S4** — entrevista para la página «Acerca de» (guía en `docs/CONTENIDO.md` §2). Requiere tiempo del propietario.
- [ ] Aviso de Flyway: PostgreSQL 18 es más nuevo que la versión de Flyway que gestiona Spring Boot 3.5.16. Las migraciones se aplican sin error; se vigila.

## Bloqueos pendientes de decisión del propietario

- **S3, para seguir:** integrar el PR #21; después, el propietario crea y publica un artículo en el panel y el agente lo comprueba en el sitio. Decidir si el frontend pasa a pnpm (`pnpm-lock.yaml`) o se queda con npm sin lock file.
- **S5 (no bloquea S3):** el DNS ya está en Cloudflare con el proxy activo (comprobado el 2026-12-06) y el propietario puso el modo SSL/TLS Full (strict). Queda el bloque de Caddy del host.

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

## Primera acción de la próxima sesión

Arrancar **S3**: pegar el prompt de S3 de `docs/PROMPTS_SESIONES.md`. La aplicación corre en el VPS (`127.0.0.1:8090`) con el sitio público y el panel desplegados, y la base migrada hasta V7.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Host `timberwolf`, usuario `phantom`. Entorno de producción con servicios existentes |
| Carpeta del proyecto | `~/Webs/redesblockchain.com` |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | 18.3 en el host, puerto 5432. Base `redesblockchain` (propiedad de `rbc_migrator`), migraciones V1–V7 aplicadas. `rbc_app` solo tiene `SELECT` e `INSERT` sobre `audit_log` y `article_revision` |
| Caddy | 2.11.2 en el host; sirve otros dominios; no hay bloque del proyecto |
| Docker | 29.4.2 + Compose v5.1.3. Contenedor `rbc-app` con la imagen de GHCR (`latest`) |
| Redis | 7 en el host (la KB lo llama broker). **No se usa** |
| Puerto de la app | `127.0.0.1:8090` (el 8080 del host está ocupado por otro servicio) |
| Tests en el VPS | `docker compose --profile test up test --abort-on-container-exit --exit-code-from test`. El host no tiene Maven; el nombre del servicio es obligatorio |
| Copia de seguridad | Las de S1 y S2 están en el home del usuario del VPS, fuera del repositorio. Las copias automáticas se definen en S5 |
| Dominio | `www.redesblockchain.com` — DNS en Cloudflare; `www` y la raíz apuntan al VPS, sin proxy. El resolver del VPS devuelve datos antiguos (caché) |
| GitHub | Remoto por SSH (`github-jsteerv`). `gh` tiene guardada la cuenta `jsteerv`: se usa con `env -u GITHUB_TOKEN gh …`, porque la variable `GITHUB_TOKEN` es de otra cuenta |
| Archivo local | `docs/PREFLIGHT.local.md` (ignorado por git): versión detallada del preflight. **No se sube** |
