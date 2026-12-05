# Cobertura de requisitos — redesblockchain.com

Cada fila indica **dónde se demuestra** el requisito en el repositorio.
Es la brújula del proyecto: si una fila queda vacía, el requisito no está
cubierto.

| Requisito | Evidencia en el código | Estado |
|---|---|---|
| Java · Spring Boot / Spring Framework | `backend/` (Spring Boot 3.3, MVC, Data JPA, Security, Thymeleaf, Actuator) | cubierto |
| Python · APIs, scripting, automatizaciones | `tools/health_check.py`, `tools/seed_content.py`, `tools/verify_indexes.py` | cubierto |
| Frontend React / SPA en JavaScript-TypeScript | `frontend/` (React 18 + TypeScript estricto + Vite), servido en `/admin` | cubierto |
| Modelado relacional avanzado · índices · tuning | `V1__init.sql` (índices con justificación en comentario, GIN sobre `tsvector`, índice parcial de publicados), `tools/verify_indexes.py` | cubierto |
| Capas de persistencia · JPA/Hibernate y SQL nativo | `ArticleRepository` (JPA/Hibernate) + `search` con consultas nativas (`@Query(nativeQuery)`) | cubierto |
| Git avanzado · trunk-based, PR reviews | `CONTRIBUTING.md`, PRs obligatorias con revisión, commits convencionales, `CODEOWNERS` | cubierto |
| Docker · Docker Compose | `backend/Dockerfile` multi-etapa, `docker-compose.yml` (app + `db` de perfil `local`) | cubierto |
| SOLID · Clean Code · patrones de diseño | Módulos por capas, repositorios/adapter, outbox, estrategia de nulabilidad explícita; `ArchitectureTest` verifica las reglas | cubierto |
| Testing automatizado · JUnit, Mockito | `ArticleTest` (JUnit 5 + AssertJ), `ArchitectureTest` (ArchUnit), `HealthEndpointTest` (Testcontainers + MockMvc sobre PostgreSQL real) | cubierto |
| *Deseable* sector financiero / pagos transaccionales | módulo `savings`: depósitos, préstamos, tasa de interés, amortización, colateral y liquidación (`savings_plan`, `savings_movement`), modelando un protocolo de lending DeFi | cubierto |
| *Deseable* mensajería asíncrona (RabbitMQ) | patrón **outbox transaccional sobre PostgreSQL** (`outbox_event` + dispatcher programado): asincronía sin instalar un broker | cubierto |
| *Deseable* infraestructura y DevOps | `docker-compose.yml`, `infra/Caddyfile` (fragmento para el Caddy del host), GitHub Actions (build + tests + imagen), healthcheck, límites de memoria | cubierto |
| AWS | Solo conceptual: el despliegue es portable a ECS/ECR documentado, sin credenciales que lo hagan verificable | no verificable |
| Oracle DB, Angular, Gitflow, MyBatis | No se usan | fuera de alcance |

**Regla de oro (del propietario):** los avances posteriores al MVP **no**
modifican el texto ya publicado en el CV ni en la carta. Este documento se
actualiza, pero las afirmaciones del CV y de la carta no se reescriben.
