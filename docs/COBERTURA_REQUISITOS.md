# Cobertura de requisitos — redesblockchain.com

Cada fila indica **dónde se demuestra** el requisito en el repositorio.
Es la brújula del proyecto: si una fila queda vacía, el requisito no está
cubierto.

> **Estado a 2026-12-07 (S6).** Cada fila dice lo que existe hoy en el código, no lo
> que el PRD planea. Lo que todavía no está se marca como pendiente, con la sesión
> en que llega. En S0 esta tabla daba por cubiertos módulos que aún no existían.

| Requisito | Evidencia en el código | Estado |
|---|---|---|
| Java · Spring Boot / Spring Framework | `backend/` (Spring Boot 3.5.16, Spring MVC, Data JPA, Security, Thymeleaf, Actuator) | cubierto |
| API REST · OpenAPI | `/api/v1` (artículos con flujo editorial y revisiones, páginas, taxonomías, medios, DevLog, usuarios, auditoría, outbox, savings, panel, contactos, suscriptores y métricas) con DTO, validación Jakarta, errores RFC 7807 y paginación; contrato en `/api/v1/openapi` y artefacto `openapi` del CI | cubierto |
| Seguridad · autenticación y autorización | `SecurityConfig` (reglas por ruta y `@PreAuthorize` en cada controlador, CSP sin `unsafe-inline`, `X-Frame-Options`, `nosniff` y `Permissions-Policy`), `AutenticacionProvider` (bloqueo temporal y límite de tasa), `LimitadorDeVentana` (límite por IP de login, contacto, newsletter, visitas y búsqueda), Actuator reducido a `health`; `AutenticacionTest`, `AutorizacionApiTest` (56 rutas × 3 casos: sin sesión, sin rol y con rol), `CabecerasSeguridadTest`, `HealthEndpointTest`, `FormulariosPublicosTest` | cubierto |
| Auditoría de acciones | `shared/audit` (`AuditService`, en la misma transacción que la acción; entidad inmutable para Hibernate), `V6__usuarios_y_auditoria.sql` (roles y `REVOKE UPDATE, DELETE` al rol de la aplicación), `AuditoriaTest`, `AuditoriaSqlTest` | cubierto |
| Python · APIs, scripting, automatizaciones | `tools/seed_content.py` (genera la migración de contenido `V3__seed_ejemplo.sql`), `tools/health_check.py`, `tools/verify_indexes.py` | cubierto |
| Contenido propio y glosario | `V16__contenido_propio.sql` (seis artículos; los seeds de V3 quedan archivados), `V17__glosario_ampliado.sql` (40 términos), `GlossaryService` con `GlosarioVista` agrupada por inicial, ADR 0016 | cubierto |
| Identidad visual | `site.css` y `frontend/src/styles.css` con los mismos tokens y fuentes autoalojadas (`static/fonts`), ADR 0015 | cubierto |
| Frontend React / SPA en JavaScript-TypeScript | `frontend/` (React 19 + TypeScript estricto + Vite 8, pnpm), servido en `/admin`: login, listado con filtros, editor Markdown con vista previa, subida de medios, dashboard y página «Comunidad» (mensajes de contacto y suscriptores); 27 tests de Vitest (`Login.test.tsx`, `ArticleList.test.tsx`, `ArticleEdit.test.tsx`, `Comunidad.test.tsx`, `api.test.ts`) | cubierto |
| Modelado relacional avanzado · índices · tuning | `V1__init.sql` (índices con justificación en comentario, GIN sobre `tsvector`, índice parcial de publicados), `V2__devlog.sql` (índice parcial del DevLog), `V4__busqueda_sin_tildes.sql` (columna generada que normaliza tildes), `tools/verify_indexes.py` | cubierto |
| Capas de persistencia · JPA/Hibernate y SQL nativo | Repositorios Spring Data (JPA/Hibernate) + SQL nativo donde hace falta: `ArticleSearchDao` (`websearch_to_tsquery`, `ts_rank` sobre `search_vector`), `PageViewDao` (contador de visitas con `INSERT ... ON CONFLICT`) y `SuscriptorDao` (alta idempotente) | cubierto |
| Git avanzado · trunk-based, PR reviews | `CONTRIBUTING.md`, PRs con revisión, commits convencionales, `CODEOWNERS` | cubierto |
| Docker · Docker Compose | `backend/Dockerfile` multi-etapa, `docker-compose.yml` (`app`, `db` de perfil `local`, `test` de perfil `test`), `docker-compose.vps.yml` (imagen de GHCR) | cubierto |
| SOLID · Clean Code · patrones de diseño | Módulos por funcionalidad con cuatro capas (`api`, `application`, `domain`, `infrastructure`); `ArchitectureTest` verifica siete reglas y rompe el build si se incumplen | cubierto |
| Testing automatizado · JUnit, Mockito | 569 tests: 189 de dominio y aplicación con JUnit 5, AssertJ y Mockito (`ArticleTest`, `PageTest`, `DevLogEntryTest`, `MediaAssetTest`, `FormatoImagenTest`, `AlmacenEnDiscoTest`, `OutboxEventTest`, `OutboxDispatcherTest`, `ProcesadorEventoTest`, `TasaTest`, `TablaAmortizacionTest`, `ColateralTest`, `PlanAhorroTest`, `ManejadorCsrfSpaTest`, `AppUserTest`, `LimitadorDeVentanaTest`, `DevLogServiceTest`, `SearchServiceTest`, `CorreoTest`, `MensajeContactoTest`, `SuscriptorTest`, `TraficoTest`, `ContactoServiceTest`, `NewsletterServiceTest`, `VisitasServiceTest`); `ArchitectureTest` (ArchUnit, 7 reglas); 373 de integración con Testcontainers y MockMvc sobre PostgreSQL real (`SitioPublicoTest`, `BusquedaIntegrationTest`, `HealthEndpointTest`, `AutenticacionTest`, `CsrfSpaTest`, `AutorizacionApiTest`, `ArticuloApiTest`, `PaginaApiTest`, `TaxonomiaApiTest`, `DevLogApiTest`, `MediosApiTest`, `UsuariosApiTest`, `AuditoriaTest`, `AuditoriaSqlTest`, `OutboxTest`, `OutboxDespachoTest`, `SavingsApiTest`, `PanelApiTest`, `PanelWebTest`, `OpenApiTest`, `FormulariosPublicosTest`, `EngagementApiTest`, `VisitasTest`, `CabecerasSeguridadTest`) | cubierto |
| Formularios públicos y métricas propias | Módulo `engagement` (visitas por artículo y día sin IP ni cookies, contacto y newsletter guardados en la base de datos, sin correo saliente), `/contacto`, API `/api/v1/contactos`, `/api/v1/suscriptores` y `/api/v1/metricas/visitas`, `V13__engagement_moderacion.sql`, ADR 0011 | cubierto |
| *Deseable* sector financiero / pagos transaccionales | Módulo `savings` (`PlanAhorro`: depósitos con interés simple diario, préstamos con amortización francesa, colateral con factor de salud y liquidación), API `/api/v1/savings`, `V9__savings_prestamos_y_colateral.sql`, `PlanAhorroTest`, `TablaAmortizacionTest`, `ColateralTest`, `TasaTest`, `SavingsApiTest` | cubierto |
| *Deseable* mensajería asíncrona (RabbitMQ) | Patrón **outbox transaccional sobre PostgreSQL**: `modules/outbox` (evento en la misma transacción que el cambio, dispatcher programado, bloqueo de fila y tope de tres intentos), `V8__flujo_editorial_y_outbox.sql`, `OutboxTest`, `OutboxDespachoTest`, `OutboxEventTest` | cubierto |
| *Deseable* infraestructura y DevOps | `docker-compose.yml`, `infra/Caddyfile` (fragmento para el Caddy del host), GitHub Actions (build + tests + imagen), healthcheck, límites de memoria, copias de seguridad y restauración probada (`tools/backup.sh`, `tools/verificar_restauracion.sh`, perfil `restore`), rollback por imagen (`tools/rollback.sh`), runbook `docs/OPERACION.md` | cubierto |
| AWS | Solo conceptual: el despliegue es portable a ECS/ECR documentado, sin credenciales que lo hagan verificable | no verificable |
| Oracle DB, Angular, Gitflow, MyBatis | No se usan | fuera de alcance |

**Regla de oro (del propietario):** los avances posteriores al MVP **no**
modifican el texto ya publicado en el CV ni en la carta. Este documento se
actualiza, pero las afirmaciones del CV y de la carta no se reescriben.
