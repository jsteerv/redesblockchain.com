# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-05
- **Sesión actual:** ninguna en curso (S1 cerrada)
- **Hito:** M1 cerrado · siguiente: M2a (sesión S2)
- **Repositorio:** <https://github.com/jsteerv/redesblockchain.com> (público)
- **Rama:** `main` — CI en verde (backend, frontend e imagen)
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

## En curso

_Nada._

## Pendiente

- [ ] **S2** — Identidad y API del panel (ver `docs/SESIONES.md`).
- [ ] **S3** — Panel en React + dominio financiero. El módulo `media` no tiene casos de uso ni endpoints hasta entonces.
- [ ] Cloudflare: el DNS ya está en Cloudflare y `www` y la raíz apuntan al VPS (comprobado el 2026-12-05). **Faltan el proxy (nube naranja) y el modo SSL/TLS Full (strict); lo hace el propietario.**
- [ ] **S4** — entrevista para la página «Acerca de» (guía en `docs/CONTENIDO.md` §2). Requiere tiempo del propietario.
- [ ] Aviso de Flyway: PostgreSQL 18 es más nuevo que la versión de Flyway que gestiona Spring Boot 3.5.16. Las migraciones se aplican sin error; se vigila.
- [ ] El esqueleto todavía genera un usuario por defecto de Spring Security al arrancar. Se sustituye en S2 por el módulo de usuarios.

## Bloqueos pendientes de decisión del propietario

- **Ninguno para S2.**
- **S5 (no bloquea S2):** el DNS ya apunta al VPS; antes de publicar hay que activar el proxy de Cloudflare y el modo SSL/TLS Full (strict).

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

## Primera acción de la próxima sesión

Arrancar **S2**: pegar el prompt de S2 de `docs/PROMPTS_SESIONES.md`. La aplicación corre en el VPS (`127.0.0.1:8090`) con el sitio público desplegado y la base migrada hasta V5.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Host `timberwolf`, usuario `phantom`. Entorno de producción con servicios existentes |
| Carpeta del proyecto | `~/Webs/redesblockchain.com` |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | 18.3 en el host, puerto 5432. Base `redesblockchain` (propiedad de `rbc_migrator`), migraciones V1–V5 aplicadas |
| Caddy | 2.11.2 en el host; sirve otros dominios; no hay bloque del proyecto |
| Docker | 29.4.2 + Compose v5.1.3. Contenedor `rbc-app` con la imagen de GHCR (`latest`) |
| Redis | 7 en el host (la KB lo llama broker). **No se usa** |
| Puerto de la app | `127.0.0.1:8090` (el 8080 del host está ocupado por otro servicio) |
| Tests en el VPS | `docker compose --profile test up test --abort-on-container-exit --exit-code-from test`. El host no tiene Maven; el nombre del servicio es obligatorio |
| Copia de seguridad | La de S1 está en el home del usuario del VPS, fuera del repositorio. Las copias automáticas se definen en S5 |
| Dominio | `www.redesblockchain.com` — DNS en Cloudflare; `www` y la raíz apuntan al VPS, sin proxy. El resolver del VPS devuelve datos antiguos (caché) |
| GitHub | Remoto por SSH (`github-jsteerv`). `gh` tiene guardada la cuenta `jsteerv`: se usa con `env -u GITHUB_TOKEN gh …`, porque la variable `GITHUB_TOKEN` es de otra cuenta |
| Archivo local | `docs/PREFLIGHT.local.md` (ignorado por git): versión detallada del preflight. **No se sube** |
