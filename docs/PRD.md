# PRD — redesblockchain.com: sitio de contenidos con panel de administración (Spring Boot)

**Estado:** BORRADOR v2, pendiente de aprobación · **Fecha:** 2026-12-03 · **Propietario:** Jesús Steer Varela · **Repositorio:** <https://github.com/jsteerv/redesblockchain.com>

> Producto del proyecto. Este documento vive dentro del repositorio y puede publicarse tal cual: describe el proyecto, no su contexto personal.
> **Filosofía 80/20:** se implementa el 20 % del esfuerzo que produce el 80 % del resultado. Todo lo que no aparece en el alcance del MVP está aquí como *fuera de alcance*, no como tarea pendiente.

---

## 1. Resumen

Sitio de contenidos sobre blockchain con **panel de administración propio**, en Spring Boot, desplegado en el VPS privado del propietario sobre su PostgreSQL y publicado en **www.redesblockchain.com** detrás de Cloudflare (DNS gestionado allí) y Caddy (TLS y reverse proxy).

Objetivo doble:
1. **Demostrar dominio técnico y liderazgo** en las áreas que el propietario quiere reforzar (Java/Spring Boot, Python, React/TypeScript, PostgreSQL, Docker, Git, pruebas automatizadas, diseño limpio) y en un sector afín a su experiencia (**finanzas**: Lending y ahorro en DeFi).
2. **Dejar algo funcionando y visible** que se pueda mostrar en una entrevista.

**Alcance temporal:** la aplicación es de duración indefinida en el código, pero el *contenido* del sitio es efímero: se reescribirá por completo en los próximos meses. No hay contenido actual que preservar.

---

## 2. Requisitos técnicos objetivo → dónde se demuestran en el repositorio

Esta tabla es la brújula del proyecto: cada requisito técnico tiene una huella verificable en el código.

| Requisito técnico | Dónde se demuestra | Estado MVP |
|---|---|---|
| Java con Spring Boot / Spring Framework | `backend/` — Spring Boot 3.x, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, Actuator | ✅ |
| Python (APIs, scripting, automatizaciones) | `backend/src/main/resources/db/migration/` en Python (generador de datasets de ejemplo) + `tools/` (utilidades CLI: health-check, carga de fixtures, verificación de índices) | ✅ |
| Frontend Angular/React/SPA en JS-TS | `frontend/` — React + TypeScript (Vite), SPA del panel de administración | ✅ |
| Modelado relacional avanzado (queries complejas, índices, tuning de conexiones) | Migraciones Flyway con índices y su justificación en comentario; consultas N+1 evitadas; `EXPLAIN ANALYZE` documentado en `docs/` | ✅ |
| Capas de persistencia (JPA/Hibernate o SQL nativo) | Spring Data JPA (Hibernate) para escrituras + **consultas SQL nativas** para búsqueda e indicadores | ✅ |
| Git avanzado (flujo, PR reviews, trunk-based) | `trunk-based` documentado en `CONTRIBUTING.md`; PRs con revisión; `CODEOWNERS`; commits convencionales | ✅ |
| Docker / Docker Compose (empaquetado y pruebas locales) | `backend/Dockerfile` multi-etapa; `docker-compose.yml` con la app y PostgreSQL opcional (perfil `local`) | ✅ |
| SOLID, Clean Code, patrones de diseño, testing automatizado (JUnit, Mockito) | Arquitectura por capas + **ArchUnit** verificando las reglas; JUnit 5, Mockito, Testcontainers, JaCoCo | ✅ |
| *Deseable:* sector financiero / pagos transaccionales | Módulo `savings` (depósitos, préstamos, tasa de interés, amortización y liquidación) modelando el dominio de un protocolo DeFi de lending sobre Ethereum (Aave) | ✅ |
| *Deseable:* mensajería asíncrona (RabbitMQ/Kafka/SQS) | Patrón **outbox transaccional sobre PostgreSQL** (tabla `outbox_event` + dispatcher programado): mensajería sin instalar un broker nuevo | ✅ |
| *Deseable:* infraestructura y DevOps | Caddy del host, Docker + Compose, GitHub Actions (build + tests + imagen), health checks, límites de memoria | ✅ |
| *Deseable:* AWS | Solo conceptual en el diseño (despliegue en VPS con portabilidad a ECS/EC2 documentada) | ⚠️ no verificable sin credenciales |
| Oracle DB / Angular / Gitflow / MyBatis | No se usan: no aportan a los objetivos y contradicen el stack elegido | ❌ fuera de alcance |

**Lo que el proyecto NO pretende:** ser un caso de estudio de arquitectura empresarial. Es una aplicación real, pequeña, bien hecha y demostrable.

---

## 3. Alcance del MVP por componente

### 3.1 Backend — Spring Boot (Java 21 LTS, Maven)

| ID | Alcance MVP | Fuera de alcance (post-MVP) |
|---|---|---|
| B1 | Módulo `content`: artículos y páginas (título, slug, resumen, cuerpo Markdown, estado, autor, fecha de publicación) | Páginas estáticas versionadas, editor visual |
| B2 | Módulo `taxonomy`: categorías y etiquetas | Taxonomías jerárquicas |
| B3 | Módulo `media`: subida de imágenes (JPG/PNG/WebP) con validación, tamaño máximo y miniatura | Conversión de formatos, CDN |
| B4 | Módulo `users`: autenticación con sesión, 2 roles (ADMIN, EDITOR), hash con bcrypt/Argon2 | SSO/OAuth, recuperación de contraseña por correo |
| B5 | Módulo `content` + `search`: búsqueda por texto completo en PostgreSQL (`tsvector` + GIN) | Búsqueda semántica / embeddings |
| B6 | Módulo `savings`: **dominio financiero** de un protocolo de lending DeFi —depósitos, préstamos, tasa de interés, amortización, colateral y liquidación— modelado sobre el dominio de Aave en Ethereum (referencia y denominación, **sin integración con la cadena**: es un modelo de dominio, no un contrato real) | Integración real con un contrato; pagos en fiat; liquidaciones on-chain |
| B7 | API REST `/api/v1` para el panel, documentada con OpenAPI | API pública versionada y consumible por terceros |
| B8 | Sitio público renderizado en servidor con Thymeleaf: portada, listado paginado, artículo, páginas, glosario, sitemap.xml, robots.txt | PWA, multi-idioma, AMP |
| B9 | Formulario de contacto y alta de newsletter **guardados en la base de datos** y visibles en el panel | Envío de correo (ver §7, decisión D7) |
| B10 | Métricas propias: contador de visitas por artículo y día | Analítica de terceros, funnels |
| B11 | Eventos de dominio por **outbox transaccional sobre PostgreSQL**: la escritura del contenido y el evento ocurren en la misma transacción; un dispatcher programado publica y marca el evento | Broker externo (RabbitMQ, SQS): no se instala ninguno en el servidor |
| B12 | Auditoría de acciones del panel (quién creó/editó/publicó) | Auditoría advanced, sellado |
| B13 | Migraciones Flyway, seeds de ejemplo | — |
| B14 | Tests: JUnit 5 + Mockito (dominio/servicios), Testcontainers (integración con PostgreSQL real), MockMvc (API), ArchUnit (capas) | Suites de carga, tests end-to-end completos |

### 3.2 Frontend — React + TypeScript (Vite)

| ID | Alcance MVP | Fuera de alcance |
|---|---|---|
| F1 | SPA del panel: login, layout, navegación | Sistema de diseño propio |
| F2 | Listado de artículos con filtro por estado y categoría; crear, editar, publicar, archivar | Multi-select, acciones masivas, drag & drop |
| F3 | Editor de contenido en Markdown con vista previa | Editor WYSIWYG, colaboración simultánea |
| F4 | Subida y galería de medios | Procesamiento de imagen |
| F5 | Dashboard: artículos publicados, visitas 30 días, suscriptores | Gráficos avanzados, exportación |
| F6 | Glosario y mensajes de contacto (lectura y moderación) | threaded |
| F7 | Cliente de API tipado a mano sobre `fetch` (contrato alineado con el OpenAPI del backend) | Generador automático desde OpenAPI, TanStack Query |

> Estética: **funcional y limpia** en el MVP. El estilo visual definitivo (la idea es «cyberpunk / TRON / Star Wars») es una tarea **post-MVP** que no bloquea nada de lo anterior.

### 3.3 Infraestructura

| ID | Alcance MVP |
|---|---|
| I1 | `docker-compose.yml`: `app` (Spring Boot + SPA compilada) y `db` (perfil `local`, solo para desarrollo). **Nada más se levanta.** Caddy y PostgreSQL son los del servidor |
| I2 | `infra/Caddyfile`: **fragmento** de sitio para añadir al `Caddyfile` existente del host (nunca un archivo que se copie encima) |
| I3 | `.env.example` con todas las variables; `.env` real fuera del repositorio |
| I4 | GitHub Actions: build + tests en PR; publicación de imagen en GHCR en `main` |
| I5 | Documentación de Cloudflare: registro `www` → IP del VPS, proxy activo, SSL/TLS **Full (strict)** |
| I6 | Health check del contenedor + Actuator |

### 3.4 Base de datos

| ID | Alcance MVP |
|---|---|
| D1 | Esquema propio del proyecto en el PostgreSQL del VPS: base `redesblockchain` y roles separados (app con DML, migrador con DDL) |
| D2 | Tablas: `app_user`, `role`, `user_role`, `article`, `article_revision`, `category`, `tag`, `article_tag`, `media_asset`, `glossary_term`, `savings_plan`, `savings_movement`, `subscriber`, `contact_message`, `page_view`, `outbox_event`, `audit_log` |
| D3 | Índices con justificación en el comentario de la migración; `tsvector` + GIN para búsqueda |

---

## 4. Arquitectura

```mermaid
flowchart LR
  U[Visitante] -->|HTTPS| CF[Cloudflare<br/>proxy + TLS]
  CF --> C[Caddy<br/>reverse proxy + TLS]
  C --> A[app:127.0.0.1:8080]
  A -->|JPA / SQL| P[(PostgreSQL<br/>del VPS)]
  A --> T[Thymeleaf<br/>sitio público]
  A --> S[Estáticos SPA<br/>/admin]
  A --> F[Volumen<br/>medios]
```

- **Un solo repositorio monolitico**, con `backend/` y `frontend/` en la raíz, más `docs/`, `tools/`, `infra/` y los ficheros de despliegue.
- **Un solo contenedor de aplicación**: la SPA compilada se copia al jar de Spring y se sirve desde `/admin` por el mismo proceso. Evita un tercer contenedor y un proxy extra.
- **Caddy del host** delante: TLS, redirección, cabeceras, compresión. Cloudflare delante de Caddy aporta CDN, WAF básico y el DNS gestionado. **No se levanta un segundo proxy ni se sobrescribe el `Caddyfile` del host**: el repositorio guarda el fragmento de sitio y el propietario lo aplica.
- **PostgreSQL del VPS**: el proyecto no instala ni administra bases de datos en el host; solo crea su base y sus roles (con autorización del propietario).
- **Sin broker de mensajería**: el patrón outbox sobre PostgreSQL cubre la asincronía del MVP sin añadir dependencias.

### Estructura del repositorio

```
redesblockchain.com/
├── backend/                     # Spring Boot (Maven)
│   ├── pom.xml · Dockerfile
│   └── src/main/java/com/redesblockchain/
│       ├── Application.java
│       ├── config/              # security, web, jackson
│       ├── shared/              # errores RFC 7807, paginación, auditoría
│       └── modules/
│           ├── content/         # articles, pages  (api, application, domain, infrastructure)
│           ├── taxonomy/        # categories, tags
│           ├── media/
│           ├── users/
│           ├── search/
│           ├── savings/         # dominio financiero
│           ├── engagement/      # contact, newsletter, métricas
│           └── outbox/          # eventos + dispatcher
├── frontend/                    # React + TS (Vite)
│   ├── package.json · vite.config.ts · tsconfig.json
│   └── src/ (api, auth, pages, components, styles)
├── tools/                       # Python: generación de datasets, health-check, verificación de índices
├── docs/                        # producto, decisiones (ADR), operación, cobertura de requisitos
├── infra/                       # Caddyfile, compose (dev), notas de Cloudflare
├── .github/workflows/           # CI
├── docker-compose.yml
├── .env.example
└── README.md
```

---

## 5. Hitos

Cada hito deja algo ejecutable y termina con una revisión del propietario. Estimación con el agente: **3 días de trabajo**.

| Hito | Contenido | Salida |
|---|---|---|
| **M0 · Cimientos** | Preflight documentado, repo inicializado, `docker-compose` (app + db), esqueleto de Spring con Actuator y health, Flyway con migración inicial, Caddyfile, CI en verde, `README` de arranque | `curl localhost:8080/actuator/health` responde UP; `docker compose up` levanta todo |
| **M1 · Lectura pública** | Módulos `content` + `taxonomy` + `media`, migración con seeds, Thymeleaf (portada, listado, artículo), búsqueda con `tsvector`, sitemap y robots, `tools/` en Python | El sitio se ve en el navegador con contenido de ejemplo |
| **M2 · Panel (mínimo demostrable)** | `users` con sesión y 2 roles, API REST del panel, SPA de React (login, CRUD de artículos, subida de medios), `savings` con su API y pruebas, eventos por outbox, auditorías | **Un artículo creado en el panel aparece publicado en el sitio** — el hito que demuestra el proyecto |
| **M3 · Operación y publicación** | Métricas, contacto y newsletter guardados en BD, hardening (cabeceras, CSP, límites, bcrypt), healthcheck, despliegue real en el VPS detrás de Cloudflare, README de operación, ADRs | `https://www.redesblockchain.com` sirviendo el sitio |
| **M4 · Pulido** (opcional) | Estética «cyberpunk / TRON» en sitio y panel, eslogan y textos de marca, glossary polishing, README final | Solo pulido; nada de lo anterior depende de él |

**Regla de corte:** si el tiempo aprieta, **M3 con M2 terminado es un proyecto entregable**. M4 es opcional.

---

## 6. Fuera de alcance (explícito)

- Envío de correo saliente (ver D7); micro-pagos reales; integración con exchange; APP móvil; multi-idioma; SSO; analítica de terceros; Kubernetes; Terraform; CI/CD con más de un entorno; clustering; alta disponibilidad; queues masivas; streaming de vídeo; moderación automática con IA.

---

## 7. Decisiones (respuestas del propietario, 2026-12-03)

| # | Decisión | Valor |
|---|---|---|
| D1 | Alcance | El descrito en §3, con el mínimo demostrable en M2 |
| D2 | Frontend del panel | **React + TypeScript** (Vite) |
| D3 | Repositorio | **https://github.com/jsteerv/redesblockchain.com** (público, ya creado) — monolitico con backend, frontend, DB y despliegue |
| D4 | Enfoque operativo | **Lo más simple y pragmático, sin instalar nada nuevo:** solo lo que ya existe en el servidor — Caddy, PostgreSQL y Docker. La app corre en un contenedor; el proxy es el del host; la base de datos es la del host |
| D5 | Entornos | **Sin staging**: es una aplicación temporal, no un sistema de producción. Un solo entorno |
| D6 | Contenido actual | El sitio está **vacío**; el contenido es efímero y se reescribirá por completo en los próximos meses |
| D7 | Correo | **No se envía correo.** Contacto y newsletter se guardan en la base de datos y se ven en el panel. Cero dependencias de SMTP |
| D8 | Extras opcionales | **Ninguno** por ahora: se revisan después del MVP |
| D9 | Nombre | **«Redes Blockchain»**; eslogan: **«La red, explicada nodo a nodo»** (M4, ADR 0015) |
| D10 | Idioma | **Español** (código, comentarios, interfaz y documentación) |
| D11 | Lombok | **No se usa**: records y constructores explícitos |
| D12 | Autonomía del agente | Máxima: confirmación de acciones **solo hasta cerrar M0**; después, modo autónomo (`--dangerously-skip-permissions`) **con la autonomía confinada a lo que vive dentro de Docker y a las operaciones de git del proyecto (commit, push de rama y apertura de PR), siempre con el plan aprobado**. El merge a `main` y todo lo demás requieren confirmación explícita. El agente debe avisar con claridad **cuándo** puede pasar ese cambio de modo |
| D13 | Gestor de paquetes del frontend | **pnpm**, con `pnpm-lock.yaml` versionado y la versión fijada en `package.json` (ADR 0010) |

### 7.2 Relación con el servidor: proyecto efímero y servidor intocable

Este proyecto **es efímero**: el sitio y su contenido se reescribirán en los próximos meses. Eso condiciona cómo se trabaja:

- **La KB del servidor (`/home/phantom/Sync/KB`) es de solo lectura.** Se consulta para saber qué hay instalado y reutilizable, y así optimizar recursos. **Nada de este proyecto se registra en la KB.**
- **No se instala nada nuevo** en el host: ni paquetes, ni servicios, ni brokers de mensajería.
- **No se modifica nada de lo que ya existe y funciona.** El Caddy del host y su `Caddyfile` se reutilizan; el repositorio guarda un *fragmento* de sitio para que el propietario lo aplique. La base de datos del host se reutiliza: el proyecto solo crea su propia base y sus roles, con autorización.
- El resultado práctico: el proyecto **añade** (contenedor, red, volumen, base de datos, entrada de sitio) y **nunca resta ni altera**.

### 7.3 Sobre D12 en la práctica

- Hasta el cierre de **M0**, el agente pide confirmación para cualquier acción.
- Al cerrar M0, el agente **informa al propietario** de que ya puede cambiar a modo autónomo, con el comando exacto (`claude --dangerously-skip-permissions`, o el conmutador del propio cliente) y de qué queda fuera del perímetro.
- **Plan antes de actuar:** cada bloque de trabajo se presenta (qué se va a hacer, comandos, qué no hacen, resultado esperado) y se espera el OK.
- Con el plan aprobado, el agente ejecuta sin volver a preguntar lo que vive dentro de Docker y las operaciones de git del proyecto: commit, push de rama y apertura de PR.
- Fuera de ese perímetro, el agente **no toca** el proxy inverso del host, systemd, firewall, DNS, certificados del host, cron, bases de datos ni paquetes del sistema: solo lo que el propietario apruebe explícitamente, comando por comando.
- El **merge a `main`** lo hace el propietario.
- Los cambios de DNS en Cloudflare los hace el propietario (o el agente, previa confirmación explícita, porque son la cuenta del cliente).
- El detalle operativo está en `CLAUDE.md` §4.

---

## 8. Riesgos

| Riesgo | Mitigación |
|---|---|
| Sobreingeniería (el modo por defecto de los agentes) | Alcance cerrado en §3; cada hito tiene un criterio de salida verificable; «fuera de alcance» explícito en §6 |
| El agente entrega código que el propietario no domina | Revisión en cada PR + checklist de comprensión al cerrar cada hito |
| Puertos 80/443 del VPS ocupados | El proxy es el **Caddy del host**, que ya los usa: se le **añade** un bloque de sitio y se recarga (`systemctl reload caddy`) con autorización del propietario. Nunca se sobrescribe su `Caddyfile` |
| Cloudflare proxy + Caddy sin certificado válido | SSL/TLS **Full (strict)** con TLS automático de Caddy; alternativa documentada: certificado de origen de Cloudflare |
| Tocar el servidor por accidente (es producción ajena) | Regla dura en §7.2 y en el prompt: no instalar nada, no modificar nada existente, KB de solo lectura, y confirmación explícita para todo lo que viva fuera de Docker |
| El sitio queda sin contenido real | Los seeds de M1 se convierten en contenido propio en M4 |
| El repo público expone algo que no debe | `.env` fuera del repo, `.gitignore` estricto, sin secretos ni datos personales en seeds |

---

## 9. Lo que se hace con este proyecto (fuera del código)

1. Con el MVP funcionando (M2), el CV y la carta incorporan **una** línea de «aprendizaje activo» / proyecto personal con Spring Boot. **Esa línea no se reescribe después** por mejoras posteriores del proyecto: los avances post-MVP no alteran el texto ya publicado en los documentos.
2. El repositorio público, con historial de commits legible, es en sí mismo una pieza de evidencia en la entrevista.
3. El diagrama, los ADRs y el README son material de conversación técnica.
