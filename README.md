# redesblockchain.com

Sitio de contenidos sobre blockchain con panel de administración propio.

- **Backend:** Spring Boot 3 (Java 21) · Spring MVC + Thymeleaf · Spring Data JPA · Flyway · PostgreSQL · Spring Security · Actuator · OpenAPI
- **Frontend:** React + TypeScript (Vite) — panel de administración en `/admin`
- **Mensajería:** patrón **outbox transaccional sobre PostgreSQL** (sin broker: no se instala nada nuevo en el servidor)
- **Infraestructura:** Docker (multi-etapa) y Docker Compose para la aplicación. El proxy inverso (Caddy) y la base de datos (PostgreSQL) son **los que ya existen en el servidor**
- **Tests:** JUnit 5, Mockito, AssertJ, Testcontainers (PostgreSQL real), MockMvc, ArchUnit, Vitest

---

## Puesta en marcha rápida (desarrollo local)

```bash
cp .env.example .env         # completar passwords
docker compose --profile local up -d db
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev   # http://localhost:5173/admin
```

Sin Docker, el backend necesita PostgreSQL local; la SPA puede hablar con el backend por el proxy de Vite (`/api` → `localhost:8080`).

## Puesta en marcha completa (contenedores)

```bash
cp .env.example .env
# Con la base de datos del servidor, basta con:
docker compose up -d --build
# Para usar el PostgreSQL incluido en lugar del del servidor:
#   docker compose --profile local up -d
```

| Servicio | Puerto | Nota |
|---|---|---|
| `app` | 8080 (interno) | Spring Boot + SPA compilada. **No se publica en el host**: el Caddy del host la enruta |
| `db` | 5432 | Solo con `--profile local`; en el servidor se usa el PostgreSQL existente |

**Caddy no se levanta aquí:** se reutiliza el del servidor. `infra/Caddyfile` contiene el *fragmento* de sitio que se añade a su configuración (lo aplica el propietario), nunca un archivo que se copie encima.

## Estructura

```
backend/    Spring Boot (Maven) — módulos por funcionalidad: api / application / domain / infrastructure
frontend/   React + TypeScript (Vite) — panel en /admin
tools/      Python — datasets de ejemplo, health-check, verificación de índices
docs/       PRD, decisiones (ADR), operación, cobertura de requisitos
infra/      Caddyfile y notas de despliegue
```

## Comandos habituales

```bash
# Backend
cd backend && ./mvnw verify              # compila y ejecuta todos los tests
cd backend && ./mvnw spring-boot:run     # arranca en local

# Frontend
cd frontend && npm install
cd frontend && npm run dev               # servidor de desarrollo
cd frontend && npm run build             # genera dist/ (lo consume el Dockerfile)
cd frontend && npm test                  # Vitest

# Utilidades Python
python3 tools/health_check.py --url http://localhost:8080/actuator/health
python3 tools/seed_content.py            # genera el dataset de ejemplo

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

## Documentación

- `docs/PRD.md` — producto, alcance del MVP y cobertura de requisitos
- `docs/CONTEXTO_TECNICO.md` — la KB del servidor manda, qué se sabe del VPS, preflight y restricciones
- `docs/ESTANDARES.md` — reglas de ingeniería (vinculantes)
- `docs/PROMPT_INICIAL.md` — primer mensaje para el agente
- `docs/adr/` — decisiones de arquitectura
- `docs/COBERTURA_REQUISITOS.md` — tabla requisito → evidencia en el código

> **Este repositorio se despliega en un VPS que ya está en producción y tiene sus propias reglas.** Antes de proponer nada, el agente debe localizar y leer la **KB del servidor** (ver `docs/PROMPT_INICIAL.md` §2): si el host ya resuelve algo de otra manera, el proyecto se adapta a la KB, no al revés.
