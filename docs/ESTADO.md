# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-05
- **Sesión actual:** **S0 en curso** (2026-12-05)
- **Hito:** M0 — plan aprobado; T1 sanitizado en local; T2 subido (falta abrir el PR); T3 sin commit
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
- [x] **S0, pasos 1–4:** KB leída, preflight de solo lectura escrito en `docs/PREFLIGHT.md` y versiones comprobadas en `docs/adr/0003-versiones-vigentes.md`.
- [x] **S0, T2:** rama `chore/versiones` subida a GitHub (Spring Boot 3.5.16, React 19.3.1, Vite 8.4.1).

## En curso

- **EN CURSO (S0):**
  - **T1 (documentación):** `docs/PREFLIGHT.md` sanitizado, `docs/adr/0003-versiones-vigentes.md` y este archivo, en la rama local `docs/s0-preflight`. Falta el push y el PR.
  - **T2 (versiones):** subido a GitHub. Falta abrir el PR para que corra el CI.
  - **T3 (puerto, red y limpieza):** código y configuración hechos y validados, sin commit.
  - No se ha tocado el servidor: ni base de datos, ni contenedores, ni Caddy.

## Pendiente

- [ ] **S0** — T1 y T2 con PR abierto y revisado, T3 commiteado y subido, base de datos y roles creados, esqueleto corriendo en el VPS y cierre de sesión (ver `docs/SESIONES.md`).
- [ ] Completar la sección 9 de `CLAUDE.md` con el resumen de la KB del servidor.
- [x] Crear `docs/PREFLIGHT.md` en S0.
- [x] Despliegue con la imagen de GHCR (`docker-compose.vps.yml`), sin compilar en el VPS.
- [ ] Configurar el DNS de Cloudflare (`www` → IP del VPS, proxy activo, SSL/TLS Full strict). **Lo hace el propietario.**
- [ ] **S4** — entrevista para la página «Acerca de» (guía en `docs/CONTENIDO.md` §2). Requiere tiempo del propietario.

## Bloqueos pendientes de decisión del propietario

- **Ninguno de decisión.** Dos cosas las hace el propietario desde su shell:
  1. El push de las ramas: en esta sesión, el clasificador de permisos rechazó los push al remoto SSH.
  2. La apertura de los PR: `gh` está autenticado con otra cuenta y no puede crearlos.
- **S5 (no bloquea S0):** el dominio está aparcado, no en Cloudflare. Hay que moverlo antes de publicar.

## Decisiones ya tomadas que no se re-litigan

- Sin broker de mensajería: patrón **outbox** sobre PostgreSQL. Hay un Redis en el host; no se usa.
- Sin segundo proxy: se usa el **Caddy del host**; `infra/Caddyfile` es un fragmento para añadir.
- Sin staging, sin correo saliente, sin extras opcionales, sin Lombok.
- Autonomía total solo después de cerrar M0, y confinada a Docker.
- La KB es de solo lectura y el proyecto no se registra en ella.
- Despliegue en el VPS: imagen de GHCR, puerto `127.0.0.1:8090`, red `bridge` de Docker.
- **Decidido por el propietario (2026-12-05):** Spring Boot 3.5.16; frontend a React 19 + Vite 8 en M0; la app se conecta al PostgreSQL del host desde la red `bridge` de Docker (sin tocar el host); puerto `8090`; sin broker (se mantiene el outbox); `docs/PREFLIGHT.md` se publica **sanitizado** (sin IPs, sin los dominios y servicios ajenos al proyecto y sin el listado del firewall).
- Aprobó el plan del Hito 0 y autorizó el T4 (crear la base `redesblockchain` y los roles `rbc_app` / `rbc_migrator`).

## Primera acción de la próxima sesión

El propietario sube la rama `docs/s0-preflight` y abre el PR de T2. Después: commit y push de T3, base de datos y roles, y `docker compose up`.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Host `timberwolf`, usuario `phantom`. Entorno de producción con servicios existentes |
| Carpeta del proyecto | `~/Webs/redesblockchain.com` (clon verificado el 2026-12-04) |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | 18.3 en el host, puerto 5432. Base `redesblockchain` y roles `rbc_app` / `rbc_migrator`: **no existen todavía** |
| Caddy | 2.11.2 en el host; sirve otros dominios; no hay bloque del proyecto |
| Docker | 29.4.2 + Compose v5.1.3. Imagen del proyecto en GHCR (`latest` y por SHA) |
| Redis | 7 en el host (la KB lo llama broker). **No se usa** |
| Puerto de la app | `127.0.0.1:8080` está ocupado por otro servicio → decidido `8090` |
| Dominio | `www.redesblockchain.com` — aparcado; no está en Cloudflare ni apunta al VPS |
| GitHub | El push lo hace el propietario con su clave SSH de `jsteerv`; `gh` no puede crear PR en este repositorio |
