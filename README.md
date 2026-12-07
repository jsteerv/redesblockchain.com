# Redes Blockchain

**La red, explicada nodo a nodo.**

Sitio de contenidos sobre blockchain con panel de administración propio. Un solo
repositorio, un solo contenedor y una sola base de datos: Spring Boot sirve el sitio
público, la API y el panel de React desde el mismo proceso.

![Portada del sitio](docs/capturas/portada.png)

## Qué hace

**Sitio público** (Thymeleaf, renderizado en el servidor)

- Artículos con categorías y etiquetas, listado paginado y búsqueda de texto completo sin tildes.
- Glosario de 40 términos agrupados por inicial.
- DevLog: una entrada por sesión de trabajo, con su fecha y sus métricas medidas.
- «Acerca de», contacto y newsletter. Los mensajes y los correos se guardan en la base de datos; no se envía correo.
- `sitemap.xml`, `robots.txt`, metadatos y Open Graph.

**Panel** (`/admin`, React + TypeScript)

- Login con sesión y dos roles: `ADMIN` y `EDITOR`.
- Flujo editorial: borrador → publicado → archivado, con una revisión por cada cambio.
- Editor Markdown con vista previa renderizada por el servidor.
- Medios, dashboard con visitas y página «Comunidad» (mensajes de contacto y suscriptores).

**API** (`/api/v1`): DTO, validación, errores RFC 7807, paginación y contrato OpenAPI.

**Dominio de ejemplo** (`savings`): depósitos, préstamos con amortización francesa, colateral con factor de salud y liquidación.

## Arquitectura

```mermaid
flowchart LR
  U[Visitante] -->|HTTPS| CF[Cloudflare<br/>DNS + proxy]
  CF --> C[Caddy del host<br/>TLS + cabeceras]
  C -->|127.0.0.1:8090| A[Contenedor rbc-app<br/>Spring Boot]
  A --> T[Thymeleaf<br/>sitio público]
  A --> S[SPA React<br/>/admin]
  A --> R[API REST<br/>/api/v1]
  A -->|JPA y SQL| P[(PostgreSQL<br/>del host)]
  A --> M[(Volumen<br/>de medios)]
```

- **Un solo contenedor de aplicación.** La SPA compilada se copia al jar y se sirve desde `/admin`: ni un segundo contenedor ni un proxy extra ([ADR 0002](docs/adr/0002-un-solo-contenedor-de-aplicacion.md)).
- **El proxy y la base de datos son los que ya existen en el servidor.** El repositorio guarda un fragmento para el Caddy del host, nunca un archivo que se copie encima; el proyecto solo crea su base y sus roles ([ADR 0004](docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md), [ADR 0014](docs/adr/0014-publicacion-en-www.md)).
- **Sin broker de mensajería.** La asincronía se resuelve con el patrón outbox sobre PostgreSQL ([ADR 0006](docs/adr/0006-flujo-editorial-y-outbox.md)).
- **Módulos por funcionalidad con cuatro capas** (`api`, `application`, `domain`, `infrastructure`). Las reglas de dependencia son tests de ArchUnit que rompen el build si se incumplen ([ADR 0001](docs/adr/0001-recordatorio-arquitectura.md)).

## Pila

| Capa | Qué |
|---|---|
| Backend | Java 21 · Spring Boot 3.5 · Spring MVC · Thymeleaf · Spring Data JPA · Spring Security · Flyway · Actuator · springdoc |
| Frontend | React 19 · TypeScript estricto · Vite 8 · pnpm |
| Base de datos | PostgreSQL (`tsvector` + GIN para la búsqueda) |
| Contenedores | Docker multi-etapa · Docker Compose |
| CI | GitHub Actions: tests de backend y frontend, imagen en GHCR y contrato OpenAPI |
| Tests | JUnit 5 · Mockito · AssertJ · Testcontainers · MockMvc · ArchUnit · Vitest |

## Puesta en marcha

Con contenedores, que es el único camino que no exige instalar nada en el servidor:

```bash
cp .env.example .env         # completar passwords
docker compose up -d --build
# Para usar el PostgreSQL incluido en lugar del del servidor:
#   docker compose --profile local up -d
```

| Servicio | Puerto | Nota |
|---|---|---|
| `app` | `127.0.0.1:8090` | Spring Boot + SPA compilada. Publicada **solo en loopback**: el Caddy del host la enruta ahí y no es accesible desde fuera |
| `db` | 5432 | Solo con `--profile local`; en el servidor se usa el PostgreSQL existente |

**Caddy no se levanta aquí:** se reutiliza el del servidor. `infra/Caddyfile` contiene el
*fragmento* de sitio que se añade a su configuración (lo aplica el propietario).

En el VPS, `bash tools/preparar_entorno.sh` genera los passwords, escribe `.env` con
permisos 600 y deja listo el SQL que crea la base de datos y los roles del proyecto.

### Desarrollo local con herramientas instaladas (opcional)

Requiere **Maven y Node** en la máquina. En el VPS no se instalan: allí se usa Docker.

```bash
cp .env.example .env
docker compose --profile local up -d db
cd backend && mvn spring-boot:run
cd frontend && pnpm install && pnpm run dev  # http://localhost:5173/admin
```

La SPA habla con el backend por el proxy de Vite (`/api` → `localhost:8080`).

## Pruebas

```bash
# Backend (requiere Maven instalado)
cd backend && mvn -B verify              # compila, tests, ArchUnit y cobertura

# Backend sin Maven en el host (el VPS no lo tiene y no se instala):
# la suite completa corre en un contenedor del perfil "test"
docker compose --profile test up test --abort-on-container-exit --exit-code-from test

# Frontend
cd frontend && pnpm install && pnpm test && pnpm run build

# Utilidades Python
python3 tools/health_check.py --url http://localhost:8090/actuator/health
```

569 tests de backend (unitarios, de integración sobre PostgreSQL real con
Testcontainers y reglas de ArchUnit) y 27 de Vitest para el panel.

## Estructura del repositorio

```
backend/    Spring Boot (Maven): módulos por funcionalidad con cuatro capas
frontend/   React + TypeScript (Vite): panel en /admin
tools/      Python y shell: contenido de ejemplo, health-check, índices, copias y rollback
docs/       PRD, estándares, decisiones (ADR), operación, cobertura de requisitos
infra/      Fragmento de Caddyfile y notas de despliegue
```

## Seguridad

- **Sesión** con cookie `RBCSESSION` (`HttpOnly`, `SameSite=Lax`, `Secure`), CSRF en todo lo que cambia estado y rotación del identificador al entrar.
- **Contraseñas** con bcrypt (coste 12), bloqueo de la cuenta 15 minutos tras 5 fallos y límite de tasa por IP en login, contacto, newsletter, visitas y búsqueda.
- **Autorización** comprobada en el servidor en cada endpoint, por ruta y con `@PreAuthorize`.
- **Cabeceras:** CSP sin `unsafe-inline`, `X-Frame-Options`, `nosniff`, `Permissions-Policy`; Actuator reducido a `health`.
- **Auditoría:** cada acción del panel se registra en `audit_log` en la misma transacción; el rol de la aplicación no puede modificarla ni borrarla.

## Operación

- **Migraciones:** Flyway se ejecuta al arrancar. Antes de una migración en producción, copia de seguridad de la base de datos del proyecto.
- **Copias de seguridad:** `tools/backup.sh` (base de datos y volumen de medios), con retención de 14 copias; `tools/verificar_restauracion.sh` restaura una copia en un PostgreSQL efímero y compara los recuentos.
- **Rollback:** por imagen, con `tools/rollback.sh`.
- **Medios:** los archivos subidos viven en el volumen `media` (`/var/lib/rbc/media` dentro del contenedor).
- **Secretos:** `.env` no se versiona; `.env.example` documenta los nombres.
- **Runbook:** `docs/OPERACION.md` — desplegar, rollback, copias, restauración, publicación en `www` y checklist de hardening.

> **Este repositorio se despliega en un VPS que ya está en producción y tiene sus propias reglas.** Antes de proponer nada, el agente debe localizar y leer la **KB del servidor** en `/home/phantom/Sync/KB` (ver `docs/CONTEXTO_TECNICO.md` §0): es de **solo lectura**, no se instala nada nuevo y no se modifica lo que ya funciona.

## Documentación

| Archivo | Para qué |
|---|---|
| `CLAUDE.md` | Reglas permanentes y punteros; Claude Code lo carga solo en cada sesión |
| `docs/PRD.md` | Producto, alcance, hitos y decisiones |
| `docs/ESTANDARES.md` | Reglas de ingeniería (vinculantes) y protocolo de sesiones |
| `docs/CONTEXTO_TECNICO.md` | Qué se sabe del servidor, preflight y restricciones |
| `docs/CONTENIDO.md` | DevLog y «Acerca de»: formato, reglas de escritura y guía de entrevista |
| `docs/SESIONES.md` | Plan de sesiones S0–S6: objetivo, alcance y criterio de salida |
| `docs/ESTADO.md` | Dónde estamos ahora (única fuente de verdad) |
| `docs/BITACORA.md` | Historial técnico de sesiones |
| `docs/OPERACION.md` | Runbook: despliegue, rollback, copias, restauración y publicación |
| `docs/COBERTURA_REQUISITOS.md` | Tabla requisito → evidencia en el código |
| `docs/adr/` | Decisiones de arquitectura, con su índice |

## Decisiones

| ADR | Decisión |
|---|---|
| [0001](docs/adr/0001-recordatorio-arquitectura.md) | Monolito modular con cuatro capas |
| [0002](docs/adr/0002-un-solo-contenedor-de-aplicacion.md) | Un solo contenedor de aplicación |
| [0003](docs/adr/0003-versiones-vigentes.md) | Versiones vigentes de la pila |
| [0004](docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md) | Ajustes de despliegue tras el preflight |
| [0005](docs/adr/0005-identidad-y-api-del-panel.md) | Identidad del panel y contrato de la API |
| [0006](docs/adr/0006-flujo-editorial-y-outbox.md) | Flujo editorial con revisiones y outbox |
| [0007](docs/adr/0007-modelo-de-dominio-savings.md) | Modelo de dominio de savings |
| [0008](docs/adr/0008-subida-y-servicio-de-medios.md) | Subida y servicio de medios |
| [0009](docs/adr/0009-panel-spa.md) | Panel SPA |
| [0010](docs/adr/0010-pnpm-en-el-frontend.md) | pnpm en el frontend |
| [0011](docs/adr/0011-metricas-contacto-y-newsletter.md) | Métricas, contacto y newsletter |
| [0012](docs/adr/0012-hardening.md) | Hardening |
| [0013](docs/adr/0013-copias-de-seguridad-y-rollback.md) | Copias de seguridad y rollback |
| [0014](docs/adr/0014-publicacion-en-www.md) | Publicación en `www` |
| [0015](docs/adr/0015-identidad-visual.md) | Identidad visual «TRON + HUD ámbar» |
| [0016](docs/adr/0016-contenido-propio-y-glosario.md) | Contenido propio y glosario ampliado |

## Cómo se construyó

El sistema se construyó en **siete sesiones** (S0–S6), una por objetivo. El contexto no
viaja en la conversación: vive en los archivos del repositorio. Al cerrar cada sesión, el
agente actualiza `docs/ESTADO.md`, añade una entrada a `docs/BITACORA.md` y escribe la
entrada del DevLog, que es la versión pública y legible de lo que se hizo.

Formato y reglas de las dos páginas de presentación: `docs/CONTENIDO.md`.
