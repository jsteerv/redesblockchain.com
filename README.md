# redesblockchain.com

Sitio de contenidos sobre blockchain con panel de administración propio.

- **Backend:** Spring Boot 3 (Java 21) · Spring MVC + Thymeleaf · Spring Data JPA · Flyway · PostgreSQL · Spring Security · Actuator · OpenAPI
- **Frontend:** React + TypeScript (Vite) — panel de administración en `/admin`
- **Mensajería:** patrón **outbox transaccional sobre PostgreSQL** (sin broker: no se instala nada nuevo en el servidor)
- **Infraestructura:** Docker (multi-etapa) y Docker Compose para la aplicación. El proxy inverso (Caddy) y la base de datos (PostgreSQL) son **los que ya existen en el servidor**
- **Tests:** JUnit 5, Mockito, AssertJ, Testcontainers (PostgreSQL real), MockMvc, ArchUnit, Vitest

---

## Puesta en marcha (contenedores) — camino recomendado

Es el único camino que no exige instalar nada en el servidor:

```bash
cp .env.example .env         # completar passwords
docker compose up -d --build
# Para usar el PostgreSQL incluido en lugar del del servidor:
#   docker compose --profile local up -d
```

En el VPS, `bash tools/preparar_entorno.sh` genera los passwords, escribe `.env` con
permisos 600 y deja listo el SQL que crea la base de datos y los roles del proyecto.

| Servicio | Puerto | Nota |
|---|---|---|
| `app` | `127.0.0.1:8090` | Spring Boot + SPA compilada. Publicada **solo en loopback**: el Caddy del host la enruta ahí y no es accesible desde fuera |
| `db` | 5432 | Solo con `--profile local`; en el servidor se usa el PostgreSQL existente |

**Caddy no se levanta aquí:** se reutiliza el del servidor. `infra/Caddyfile` contiene el *fragmento* de sitio que se añade a su configuración (lo aplica el propietario), nunca un archivo que se copie encima.

## Desarrollo local con herramientas instaladas (opcional)

Requiere **Maven y Node** en la máquina. En el VPS no se instalan: allí se usa Docker.

```bash
cp .env.example .env
docker compose --profile local up -d db
cd backend && mvn spring-boot:run
cd frontend && pnpm install && pnpm run dev  # http://localhost:5173/admin
```

La SPA habla con el backend por el proxy de Vite (`/api` → `localhost:8080`).

## Estructura

```
backend/    Spring Boot (Maven) — módulos por funcionalidad: api / application / domain / infrastructure
frontend/   React + TypeScript (Vite) — panel en /admin
tools/      Python — datasets de ejemplo, health-check, verificación de índices
docs/       PRD, decisiones (ADR), operación, cobertura de requisitos
infra/      Caddyfile y notas de despliegue
```

## Panel y API

- **Acceso:** `/admin/login`. La sesión es una cookie `HttpOnly`; el primer ADMIN se crea al arrancar con `ADMIN_EMAIL` y `ADMIN_PASSWORD`.
- **Roles:** `ADMIN` (todo, más usuarios, auditoría, mensajes de contacto y suscriptores) y `EDITOR` (contenido, taxonomías, medios y DevLog).
- **API:** `/api/v1`, con DTO, validación, errores RFC 7807 y paginación (`page` desde 0, `size` hasta 100). El contrato OpenAPI se sirve en `/api/v1/openapi` (requiere sesión) y el CI lo publica como artefacto `openapi`.
- **Seguridad:** bcrypt (coste 12), CSRF en las operaciones que cambian estado, bloqueo temporal de la cuenta tras 5 fallos y límite de tasa por IP.
- **Auditoría:** cada acción del panel se registra en `audit_log` en la misma transacción; solo el ADMIN la consulta (`GET /api/v1/auditoria`).

## Formularios públicos y métricas

- **Contacto** (`/contacto`): el mensaje se guarda en `contact_message` y se modera desde el panel (marcar como leído, archivar). No se envía correo.
- **Newsletter:** el alta se guarda en `subscriber`; es idempotente por correo y la baja se marca desde el panel.
- **Visitas:** contador propio por artículo y día (`page_view`), sin IP ni cookies. El panel muestra las de los últimos 30 días.
- Los tres tienen límite de tasa por IP. Las decisiones están en `docs/adr/0011-metricas-contacto-y-newsletter.md`.

## Comandos habituales

```bash
# Backend (requiere Maven instalado)
cd backend && mvn -B verify              # compila, tests, ArchUnit, cobertura
cd backend && mvn spring-boot:run        # arranca en local

# Backend sin Maven en el host (el VPS no lo tiene y no se instala):
# la suite completa corre en un contenedor del perfil "test"
docker compose --profile test up test --abort-on-container-exit --exit-code-from test

# Frontend
cd frontend && pnpm install
cd frontend && pnpm run dev              # servidor de desarrollo
cd frontend && pnpm run build            # genera dist/ (lo consume el Dockerfile)
cd frontend && pnpm test                 # Vitest

# Utilidades Python
python3 tools/health_check.py --url http://localhost:8090/actuator/health
python3 tools/seed_content.py            # genera la migración de contenido de ejemplo (V3)

# Contenedores
docker compose up -d --build
docker compose logs -f app
```

## Notas de operación

- **Servidor intocable:** este proyecto es efímero y no instala nada ni modifica lo que ya funciona. Caddy y PostgreSQL son los del servidor; la KB del servidor (`/home/phantom/Sync/KB`) es de solo lectura.
- **Migraciones:** Flyway se ejecuta al arrancar. Antes de una migración en producción, copia de seguridad de la base de datos del proyecto.
- **Medios:** los archivos subidos viven en el volumen `media` (`/var/lib/rbc/media` dentro del contenedor).
- **Cifrado y secretos:** `.env` no se versiona; `.env.example` documenta los nombres.
- **Cloudflare:** el DNS y el proxy se configuran desde el panel de Cloudflare (ver `infra/Caddyfile`). El origen TLS lo emite el Caddy del host.
- **Runbook:** `docs/OPERACION.md` — desplegar, rollback, copias de seguridad, restauración, publicación en `www` y checklist de hardening.

## Documentación

- `CLAUDE.md` — reglas permanentes y punteros; **Claude Code lo carga solo en cada sesión**
- `docs/PRD.md` — producto, alcance del MVP y cobertura de requisitos
- `docs/CONTEXTO_TECNICO.md` — la KB del servidor, qué se sabe del VPS, preflight y restricciones
- `docs/ESTANDARES.md` — reglas de ingeniería (vinculantes) y protocolo de sesiones
- `docs/CONTENIDO.md` — **DevLog y Acerca de:** formato, reglas de escritura y guía de entrevista
- `docs/SESIONES.md` — plan de sesiones S0–S6: objetivo, alcance y criterio de salida de cada una
- `docs/PROMPTS_SESIONES.md` — prompt a pegar al abrir cada sesión
- `docs/ESTADO.md` — **dónde estamos ahora** (única fuente de verdad)
- `docs/BITACORA.md` — historial técnico de sesiones
- `docs/PROMPT_INICIAL.md` — primer mensaje de la sesión S0
- `docs/adr/` — decisiones de arquitectura
- `docs/OPERACION.md` — runbook: despliegue, rollback, copias, restauración y publicación
- `docs/COBERTURA_REQUISITOS.md` — tabla requisito → evidencia en el código

## Cómo se construye (varias sesiones)

El sistema se construye en **siete sesiones** (S0–S6). El contexto no viaja en la conversación: vive en los archivos del repositorio.

1. Abrir Claude Code en la carpeta del proyecto (el `CLAUDE.md` se carga solo).
2. Pegar el prompt de la sesión que toque (`docs/PROMPTS_SESIONES.md`; S0 usa `docs/PROMPT_INICIAL.md`).
3. El agente lee `docs/ESTADO.md`, ejecuta la sesión y al cerrarla actualiza `ESTADO.md` y `BITACORA.md`, **escribe la entrada del DevLog**, hace commit y push, y muestra el prompt de la siguiente.

## Las dos páginas de presentación

El sitio incluye dos páginas públicas, accesibles desde el menú principal, que cuentan el proyecto y a su autor:

- **DevLog** — una entrada por sesión, con la fecha de ejecución y los pasos realizados, en forma concisa y legible. Lo escribe el agente al cerrar cada sesión.
- **Acerca de** — la presentación personal del propietario. Se redacta en la sesión S4 a partir de una entrevista, y se publica solo con su aprobación.

Formato, reglas de escritura y guía de la entrevista: `docs/CONTENIDO.md`.

> **Este repositorio se despliega en un VPS que ya está en producción y tiene sus propias reglas.** Antes de proponer nada, el agente debe localizar y leer la **KB del servidor** en `/home/phantom/Sync/KB` (ver `docs/CONTEXTO_TECNICO.md` §0): es de **solo lectura**, no se instala nada nuevo y no se modifica lo que ya funciona.
