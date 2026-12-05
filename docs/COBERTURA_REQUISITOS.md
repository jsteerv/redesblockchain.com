# Cobertura de requisitos — redesblockchain.com

Cada fila indica **dónde se demuestra** el requisito en el repositorio.
Es la brújula del proyecto: si una fila queda vacía, el requisito no está
cubierto.

> **Estado a 2026-12-05 (S1).** Cada fila dice lo que existe hoy en el código, no lo
> que el PRD planea. Lo que todavía no está se marca como pendiente, con la sesión
> en que llega. En S0 esta tabla daba por cubiertos módulos que aún no existían.

| Requisito | Evidencia en el código | Estado |
|---|---|---|
| Java · Spring Boot / Spring Framework | `backend/` (Spring Boot 3.5.16, Spring MVC, Data JPA, Security, Thymeleaf, Actuator) | cubierto |
| Python · APIs, scripting, automatizaciones | `tools/seed_content.py` (genera la migración de contenido `V3__seed_ejemplo.sql`), `tools/health_check.py`, `tools/verify_indexes.py` | cubierto |
| Frontend React / SPA en JavaScript-TypeScript | `frontend/` (React 19 + TypeScript estricto + Vite 8), servido en `/admin`. El panel con login, listado y editor es la sesión S3 | esqueleto; pendiente S3 |
| Modelado relacional avanzado · índices · tuning | `V1__init.sql` (índices con justificación en comentario, GIN sobre `tsvector`, índice parcial de publicados), `V2__devlog.sql` (índice parcial del DevLog), `V4__busqueda_sin_tildes.sql` (columna generada que normaliza tildes), `tools/verify_indexes.py` | cubierto |
| Capas de persistencia · JPA/Hibernate y SQL nativo | Repositorios Spring Data (JPA/Hibernate) + `ArticleSearchDao` con SQL nativo (`websearch_to_tsquery`, `ts_rank` sobre `search_vector`) | cubierto |
| Git avanzado · trunk-based, PR reviews | `CONTRIBUTING.md`, PRs con revisión, commits convencionales, `CODEOWNERS` | cubierto |
| Docker · Docker Compose | `backend/Dockerfile` multi-etapa, `docker-compose.yml` (`app`, `db` de perfil `local`, `test` de perfil `test`), `docker-compose.vps.yml` (imagen de GHCR) | cubierto |
| SOLID · Clean Code · patrones de diseño | Módulos por funcionalidad con cuatro capas (`api`, `application`, `domain`, `infrastructure`); `ArchitectureTest` verifica siete reglas y rompe el build si se incumplen | cubierto |
| Testing automatizado · JUnit, Mockito | `ArticleTest`, `PageTest`, `DevLogEntryTest`, `MediaAssetTest` (JUnit 5 + AssertJ); `DevLogServiceTest`, `SearchServiceTest` (Mockito); `ArchitectureTest` (ArchUnit); `SitioPublicoTest`, `BusquedaIntegrationTest`, `HealthEndpointTest` (Testcontainers + MockMvc sobre PostgreSQL real) | cubierto |
| *Deseable* sector financiero / pagos transaccionales | Módulo `savings` (depósitos, préstamos, tasa de interés, amortización, colateral y liquidación). Las tablas `savings_plan` y `savings_movement` están en `V1__init.sql`; el modelo de dominio llega en S3 | pendiente S3 |
| *Deseable* mensajería asíncrona (RabbitMQ) | Patrón **outbox transaccional sobre PostgreSQL**: la tabla `outbox_event` está en `V1__init.sql`; el dispatcher llega en S3 | pendiente S3 |
| *Deseable* infraestructura y DevOps | `docker-compose.yml`, `infra/Caddyfile` (fragmento para el Caddy del host), GitHub Actions (build + tests + imagen), healthcheck, límites de memoria | cubierto |
| AWS | Solo conceptual: el despliegue es portable a ECS/ECR documentado, sin credenciales que lo hagan verificable | no verificable |
| Oracle DB, Angular, Gitflow, MyBatis | No se usan | fuera de alcance |

**Regla de oro (del propietario):** los avances posteriores al MVP **no**
modifican el texto ya publicado en el CV ni en la carta. Este documento se
actualiza, pero las afirmaciones del CV y de la carta no se reescriben.
