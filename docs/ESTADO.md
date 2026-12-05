# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-05
- **Sesión actual:** S1 en curso
- **Hito:** M1 (sesión S1) en curso
- **Repositorio:** <https://github.com/jsteerv/redesblockchain.com> (público)
- **Rama:** `feat/s1-lectura-publica` (sin integrar) — `main` sigue con el CI en verde
- **Plan:** siete sesiones, S0–S6 (`docs/SESIONES.md`)

## Hecho

- [x] Esqueleto del repositorio publicado (backend Spring Boot, frontend React+TS, tools Python, `infra/Caddyfile`, `docker-compose.yml`, CI, ADRs, docs).
- [x] Documentos de producto en `docs/`: PRD, ESTANDARES, CONTEXTO_TECNICO, COBERTURA_REQUISITOS, PROMPT_INICIAL.
- [x] Plan de sesiones y persistencia de contexto: `CLAUDE.md`, `docs/SESIONES.md`, `docs/PROMPTS_SESIONES.md`, `docs/ESTADO.md`, `docs/BITACORA.md`.
- [x] **Dos páginas de presentación definidas:** `docs/CONTENIDO.md` (formato del DevLog, reglas de escritura y guía de la entrevista del «Acerca de») + migración `V2__devlog.sql`.
- [x] `.gitattributes` con `* text=auto eol=lf` (LF en el repo; el despliegue es Linux).
- [x] `.dockerignore` (contexto de build mínimo; sin `.git`, `node_modules` ni `target`).
- [x] **CI en verde en `main`:** backend (compila + 8 tests, incluidas las reglas de ArchUnit y el test de integración), frontend (build) e **imagen Docker publicada en GHCR** (con tag `latest` y por SHA).
- [x] `docker-compose.vps.yml`: override para desplegar en el VPS con la imagen ya construida, sin compilar en el servidor.
- [x] Repositorio clonado en el VPS: `~/Webs/redesblockchain.com` (host `timberwolf`).
- [x] **S0 · Cimientos (M0):**
  - Preflight del VPS en `docs/PREFLIGHT.md` (sanitizado) y resumen de la KB en `CLAUDE.md` §9.
  - Versiones actualizadas: Spring Boot 3.5.16, React 19.3.1, Vite 8.4.1 (`docs/adr/0003-versiones-vigentes.md`).
  - Base `redesblockchain` y roles `rbc_app` / `rbc_migrator` creados en el PostgreSQL del host; migraciones V1 y V2 aplicadas.
  - Aplicación corriendo en el VPS: contenedor `rbc-app`, red `bridge`, `127.0.0.1:8090`. `/actuator/health` → `UP`, contenedor `healthy`.
  - Ajustes de despliegue en `docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md`.
  - PR #1 (versiones), #2 (documentación), #3 (puerto y red) y #4 (salud pública) integrados.

## En curso

- **S1 (M1):** contenido, lectura pública y las dos páginas de presentación. Rama `feat/s1-lectura-publica`.
  Código y tests escritos; pendiente de verificar la suite, abrir el PR y desplegar.

## Pendiente

- [ ] **S1** — Contenido, lectura pública y las dos páginas de presentación (ver `docs/SESIONES.md`).
- [x] Completar la sección 9 de `CLAUDE.md` con el resumen de la KB del servidor.
- [x] Crear `docs/PREFLIGHT.md` en S0.
- [x] Despliegue con la imagen de GHCR (`docker-compose.vps.yml`), sin compilar en el VPS.
- [ ] Configurar el DNS de Cloudflare (`www` → IP del VPS, proxy activo, SSL/TLS Full strict). **Lo hace el propietario.** Hoy el dominio está aparcado, no en Cloudflare.
- [ ] **S4** — entrevista para la página «Acerca de» (guía en `docs/CONTENIDO.md` §2). Requiere tiempo del propietario.
- [ ] Aviso de Flyway: PostgreSQL 18 es más nuevo que la versión de Flyway que gestiona Spring Boot 3.5.16. Las migraciones se aplican sin error; se vigila en S1.

## Bloqueos pendientes de decisión del propietario

- **Ninguno para S1.**
- **S5 (no bloquea S1):** el dominio está aparcado, no en Cloudflare. Hay que moverlo antes de publicar.

## Decisiones ya tomadas que no se re-litigan

- Sin broker de mensajería: patrón **outbox** sobre PostgreSQL. Hay un Redis en el host; no se usa.
- Sin segundo proxy: se usa el **Caddy del host**; `infra/Caddyfile` es un fragmento para añadir.
- Sin staging, sin correo saliente, sin extras opcionales, sin Lombok.
- Autonomía total solo después de cerrar M0, y confinada a Docker.
- La KB es de solo lectura y el proyecto no se registra en ella.
- Despliegue en el VPS: imagen de GHCR, puerto `127.0.0.1:8090`, red `bridge` de Docker.
- **S0 (2026-12-05):** Spring Boot 3.5.16; frontend a React 19 + Vite 8; `docs/PREFLIGHT.md` publicado sanitizado; el merge a `main` lo hace el propietario (el agente abre los PR y sube las ramas).

## Primera acción de la próxima sesión

Arrancar **S1**: pegar el prompt de S1 de `docs/PROMPTS_SESIONES.md`. La aplicación ya corre en el VPS (`127.0.0.1:8090`) con la base `redesblockchain` migrada.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Host `timberwolf`, usuario `phantom`. Entorno de producción con servicios existentes |
| Carpeta del proyecto | `~/Webs/redesblockchain.com` |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | 18.3 en el host, puerto 5432. Base `redesblockchain` (propiedad de `rbc_migrator`), migraciones V1 y V2 aplicadas |
| Caddy | 2.11.2 en el host; sirve otros dominios; no hay bloque del proyecto |
| Docker | 29.4.2 + Compose v5.1.3. Contenedor `rbc-app` con la imagen de GHCR (`latest`) |
| Redis | 7 en el host (la KB lo llama broker). **No se usa** |
| Puerto de la app | `127.0.0.1:8090` (el 8080 del host está ocupado por otro servicio) |
| Dominio | `www.redesblockchain.com` — aparcado; no está en Cloudflare ni apunta al VPS |
| GitHub | Remoto por SSH (`github-jsteerv`). `gh` tiene guardada la cuenta `jsteerv`: se usa con `env -u GITHUB_TOKEN gh …`, porque la variable `GITHUB_TOKEN` es de otra cuenta |
| Archivo local | `docs/PREFLIGHT.local.md` (ignorado por git): versión detallada del preflight. **No se sube** |
