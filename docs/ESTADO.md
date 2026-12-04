# ESTADO — dónde estamos

> **Única fuente de verdad del estado del proyecto.** La lee el agente al empezar cada sesión y la actualiza al cerrarla (y en cada punto de control si algo queda a medias).
> Si algo no está aquí, la sesión siguiente no lo sabe.

- **Última actualización:** 2026-12-04
- **Sesión actual:** ninguna en curso (pendiente de arrancar S0 en el VPS)
- **Hito:** M0 sin empezar
- **Repositorio:** <https://github.com/jsteerv/redesblockchain.com> (público)
- **Rama:** `main`

## Hecho

- [x] Esqueleto del repositorio publicado (backend Spring Boot, frontend React+TS, tools Python, `infra/Caddyfile`, `docker-compose.yml`, CI, ADRs, docs).
- [x] Documentos de producto en `docs/`: PRD, ESTANDARES, CONTEXTO_TECNICO, COBERTURA_REQUISITOS, PROMPT_INICIAL.
- [x] Plan de sesiones y persistencia de contexto: `CLAUDE.md`, `docs/SESIONES.md`, `docs/PROMPTS_SESIONES.md`, `docs/ESTADO.md`, `docs/BITACORA.md`.
- [x] `.gitattributes` con `* text=auto eol=lf` (LF en el repo; el despliegue es Linux).
- [x] `.dockerignore` (contexto de build mínimo; sin `.git`, `node_modules` ni `target`).
- [x] Job de **frontend** del CI en verde.
- [x] El backend **compila** y `ArticleTest` pasa (3 tests). Los fallos anteriores eran del scaffold, ya corregidos: ver `docs/BITACORA.md`.

## En curso

_Nada._

## Pendiente

- [ ] **S0** — Preflight del VPS + lectura de la KB + plan del Hito 0 (ver `docs/SESIONES.md`).
- [ ] Confirmar en el runner que `mvn -B verify` queda en verde (tres rondas de CI fallaron por errores del scaffold; la tercera era una regla de ArchUnit sin clases que evaluar).
- [ ] Confirmar que el job **Imagen Docker** pasa: corre por primera vez cuando el backend quede verde.
- [ ] Completar la sección 9 de `CLAUDE.md` con el resumen de la KB del servidor.
- [ ] Crear `docs/PREFLIGHT.md` en S0.
- [ ] Configurar el DNS de Cloudflare (`www` → IP del VPS, proxy activo, SSL/TLS Full strict). **Lo hace el propietario.**

## Bloqueos pendientes de decisión del propietario

_Ninguno._

## Decisiones ya tomadas que no se re-litigan

- Sin broker de mensajería: patrón **outbox** sobre PostgreSQL.
- Sin segundo proxy: se usa el **Caddy del host**; `infra/Caddyfile` es un fragmento para añadir.
- Sin staging, sin correo saliente, sin extras opcionales, sin Lombok.
- Autonomía total solo después de cerrar M0, y confinada a Docker.
- La KB es de solo lectura y el proyecto no se registra en ella.

## Primera acción de la próxima sesión

Arrancar **S0** en el VPS: clonar el repo, pegar `docs/PROMPT_INICIAL.md` en Claude Code, y que el agente lea la KB y haga el preflight antes de proponer el plan del Hito 0.

## Entorno conocido

| Dato | Valor |
|---|---|
| VPS | Entorno de producción con servicios existentes. Usuario `phantom` |
| KB | `/home/phantom/Sync/KB` — **solo lectura** |
| PostgreSQL | Instalado en el host (versión por detectar en S0) |
| Caddy | Instalado en el host; sirve otros dominios (por detectar en S0) |
| Docker | Base de la ejecución de la app |
| Dominio | `www.redesblockchain.com`, DNS en Cloudflare (cuenta del propietario) |
