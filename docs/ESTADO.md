# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-05
- **Sesión actual:** ninguna en curso (pendiente de arrancar S0 en el VPS)
- **Hito:** M0 sin empezar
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
- [x] **CI en verde en `main`:** backend (compila + 6 tests, incluidas las reglas de ArchUnit), frontend (build) e **imagen Docker publicada en GHCR** (con tag `latest` y por SHA).
- [x] `docker-compose.vps.yml`: override para desplegar en el VPS con la imagen ya construida, sin compilar en el servidor.
- [x] Repositorio clonado en el VPS: `~/Webs/redesblockchain.com` (host `timberwolf`).

## En curso

_Nada._

## Pendiente

- [ ] **S0** — Preflight del VPS + lectura de la KB + plan del Hito 0 (ver `docs/SESIONES.md`).
- [ ] Completar la sección 9 de `CLAUDE.md` con el resumen de la KB del servidor.
- [ ] Crear `docs/PREFLIGHT.md` en S0.
- [ ] Decidir en S0 si el despliegue usa la imagen de GHCR (`docker-compose.vps.yml`, sin compilar en el VPS) o compila en el servidor. **Recomendado: la imagen**, por recursos.
- [ ] Configurar el DNS de Cloudflare (`www` → IP del VPS, proxy activo, SSL/TLS Full strict). **Lo hace el propietario.**
- [ ] **S4** — entrevista para la página «Acerca de» (guía en `docs/CONTENIDO.md` §2). Requiere tiempo del propietario.

## Bloqueos pendientes de decisión del propietario

_Ninguno._

## Decisiones ya tomadas que no se re-litigan

- Sin broker de mensajería: patrón **outbox** sobre PostgreSQL.
- Sin segundo proxy: se usa el **Caddy del host**; `infra/Caddyfile` es un fragmento para añadir.
- Sin staging, sin correo saliente, sin extras opcionales, sin Lombok.
- Autonomía total solo después de cerrar M0, y confinada a Docker.
- La KB es de solo lectura y el proyecto no se registra en ella.

## Primera acción de la próxima sesión

Arrancar **S0** en el VPS: el repositorio ya está clonado en `~/Webs/redesblockchain.com` (host `timberwolf`, usuario `phantom`). Pegar `docs/PROMPT_INICIAL.md` en Claude Code y que el agente lea la KB y haga el preflight antes de proponer el plan del Hito 0.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Host `timberwolf`, usuario `phantom`. Entorno de producción con servicios existentes |
| Carpeta del proyecto | `~/Webs/redesblockchain.com` (clon verificado el 2026-12-04) |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | Instalado en el host (versión por detectar en S0) |
| Caddy | Instalado en el host; sirve otros dominios (por detectar en S0) |
| Docker | Base de la ejecución de la app |
| Dominio | `www.redesblockchain.com`, DNS en Cloudflare (cuenta del propietario) |
