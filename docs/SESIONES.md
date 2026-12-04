# Plan de sesiones

> La construcción del sistema se reparte en **seis sesiones** (S0–S5). Cada sesión tiene **un objetivo**, un alcance cerrado y un criterio de salida verificable.
> El contexto no viaja en la conversación: viaja en los archivos. Ver `CLAUDE.md` §7 y §8 (rituales de inicio y cierre) y `docs/ESTADO.md`.

## Principio de diseño: por qué no se pierde el contexto

| Mecanismo | Qué resuelve |
|---|---|
| `CLAUDE.md` en la raíz | Claude Code lo carga **solo** en cada sesión: reglas permanentes, comandos, punteros y resumen de la KB |
| `docs/ESTADO.md` | **Dónde estamos.** Se lee al abrir y se reescribe al cerrar. Si algo no está aquí, la sesión siguiente no lo sabe |
| `docs/BITACORA.md` | Historial append-only: qué se hizo, qué falló y por qué |
| `docs/PREFLIGHT.md` | Hechos del servidor, se escriben **una vez** (S0) y se reutilizan: no se re-descubre el entorno en cada sesión |
| `docs/adr/` | Decisiones de arquitectura con su justificación |
| `docs/SESIONES.md` (este archivo) | Qué toca en cada sesión y qué debe quedar listo para la siguiente |
| Commits y PRs | Memoria transaccional: cada sesión deja la rama integrada o documentada |

**Reglas que lo sostienen**

1. **Nada importante vive solo en el chat.** Si una decisión, un bloqueo o un hallazgo no está en un archivo del repositorio, se pierde.
2. **Ritual de inicio:** leer `docs/ESTADO.md` + la sección de la sesión de hoy + confirmar al propietario qué se retoma.
3. **Ritual de cierre:** actualizar `ESTADO.md`, añadir entrada a `BITACORA.md`, ADR si aplica, commit, push y mostrar el prompt de la próxima sesión.
4. **Puntos de control:** si una sesión se interrumpe a mitad, `ESTADO.md` debe decirlo («EN CURSO: …»). Se actualiza al empezar algo que no se termina en el acto.
5. **Una sesión, un objetivo.** No se mezclan hitos; si algo se desvía, se anota en `ESTADO.md` como pendiente de la sesión que corresponda.
6. **Los bloqueos se declaran.** Si hace falta una decisión del propietario, se escribe en `ESTADO.md` → «Bloqueos pendientes» y no se avanza a ciegas.

## Resumen

| Sesión | Hito | Objetivo | Sale de la sesión |
|---|---|---|---|
| **S0** | M0 | Cimientos: conocer el servidor y dejar el esqueleto corriendo | `/actuator/health` UP en el VPS, CI verde, `PREFLIGHT.md` y `CLAUDE.md` §9 completos |
| **S1** | M1 | Contenido y lectura pública | El sitio se ve en el navegador con artículos de ejemplo |
| **S2** | M2a | Identidad y API del panel | Login con sesión y roles; API de contenido documentada |
| **S3** | M2b | Panel en React + dominio financiero | **Un artículo creado en el panel aparece publicado en el sitio** (mínimo demostrable) |
| **S4** | M3 | Operación y publicación | `www.redesblockchain.com` servida por la aplicación |
| **S5** | M4 | Pulido (opcional) | Estética definitiva, textos de marca, README final |

---

## S0 · Cimientos (M0)

**Objetivo:** conocer el servidor real y dejar el esqueleto corriendo y verificado.

**Entrada:** repositorio ya publicado con el esqueleto. No hay código de negocio que escribir todavía.

**Alcance**

1. Leer los documentos de `docs/` y la **KB del servidor** (`/home/phantom/Sync/KB`, solo lectura).
2. Preflight de solo lectura → `docs/PREFLIGHT.md`, contrastado con la KB.
3. Verificar versiones vigentes (Java 21 LTS, Spring Boot 3.x, Maven, Node 22, React, Vite) → ADR.
4. Presentar el plan del Hito 0 y **esperar el OK** del propietario.
5. Con el OK: levantar el esqueleto con Docker Compose, comprobar `/actuator/health`, dejar el CI en verde y crear `CLAUDE.md` §9 (resumen de la KB).

**Criterio de salida**

- [ ] `docs/PREFLIGHT.md` escrito, sin secretos.
- [ ] `CLAUDE.md` §9 con el resumen de la KB.
- [ ] `curl localhost:8080/actuator/health` → `UP` en el VPS.
- [ ] CI en verde en `main`.
- [ ] `docs/ESTADO.md` y `docs/BITACORA.md` actualizados.
- [ ] El agente informa al propietario de que ya puede pasar a modo autónomo (D12) y de qué queda fuera del perímetro.

**No entra:** contenido, panel, despliegue en `www`.

---

## S1 · Contenido y lectura pública (M1)

**Objetivo:** que el sitio se vea con contenido real de ejemplo.

**Alcance**

- Módulos `content` (artículos y páginas), `taxonomy` (categorías y etiquetas) y `media`.
- Migraciones Flyway y seeds de ejemplo (`tools/seed_content.py`).
- Thymeleaf: portada, listado paginado, página de artículo, páginas por slug, glosario.
- Búsqueda de texto completo con `tsvector` + índice GIN.
- `sitemap.xml`, `robots.txt`, metadatos y Open Graph.
- Tests de dominio y de integración con Testcontainers.

**Criterio de salida**

- [ ] El sitio se ve en el navegador con artículos de ejemplo.
- [ ] La búsqueda devuelve resultados relevantes.
- [ ] `mvn -B verify` en verde y reglas de ArchUnit pasando.
- [ ] `docs/COBERTURA_REQUISITOS.md` al día.

**No entra:** autenticación, panel, escritura desde la interfaz.

---

## S2 · Identidad y API del panel (M2a)

**Objetivo:** que el panel tenga quién entra y con qué permisos, y una API bien definida.

**Alcance**

- Módulo `users`: sesión con cookie HttpOnly, CSRF, hash bcrypt, dos roles (ADMIN, EDITOR), límite de tasa en el login, bloqueo temporal.
- API REST `/api/v1` para contenido, taxonomías y medios: DTO, validación, errores RFC 7807, paginación.
- OpenAPI generado y publicado como artefacto de CI.
- Auditoría de acciones del panel.
- Autorización comprobada **en el servidor**, endpoint por endpoint.

**Criterio de salida**

- [ ] Login y logout funcionan; los roles restringen de verdad.
- [ ] La API responde y está documentada en OpenAPI.
- [ ] Tests de seguridad (MockMvc) en verde.

**No entra:** la SPA del panel (S3).

---

## S3 · Panel en React + dominio financiero (M2b) — mínimo demostrable

**Objetivo:** el hito que demuestra el proyecto: **crear un artículo en el panel y verlo publicado en el sitio**.

**Alcance**

- SPA React + TypeScript: login, listado con filtros, editor Markdown con vista previa, subida de medios, dashboard con indicadores.
- Módulo `savings`: depósitos, préstamos, tasa, amortización, colateral y liquidación (modelo de dominio, **sin integración con la cadena**).
- Patrón **outbox** sobre PostgreSQL: eventos de dominio y dispatcher programado.
- Flujo editorial: BORRADOR → PUBLICADO → ARCHIVADO, con revisiones.
- Vitest para los flujos clave de la SPA.

**Criterio de salida**

- [ ] Un artículo creado en el panel aparece publicado en el sitio.
- [ ] El módulo `savings` tiene su API y sus pruebas.
- [ ] CI en verde, cobertura sobre dominio y aplicación.
- [ ] **Aviso al propietario:** este es el punto en que el CV y la carta incorporan la línea del proyecto personal. Los avances posteriores **no** modifican ese texto.

---

## S4 · Operación y publicación (M3)

**Objetivo:** publicar en `www` y dejar la operación resuelta.

**Alcance**

- Métricas propias (visitas por artículo y día), formulario de contacto y newsletter **guardados en la base de datos** (sin correo saliente).
- Hardening: cabeceras, CSP, límites de tasa, validación de subidas, medios fuera de rutas ejecutables, Actuator restringido.
- Copias de seguridad con `pg_dump` y **restauración probada**.
- Despliegue real: contenedor en el VPS, fragmento de `infra/Caddyfile` añadido al Caddy del host (lo aplica el propietario), DNS en Cloudflare.
- README de operación y ADRs pendientes.

**Criterio de salida**

- [ ] `https://www.redesblockchain.com` servida por la aplicación.
- [ ] Copia de seguridad automática y una restauración probada.
- [ ] Rollback probado: volver a la imagen anterior.
- [ ] Checklist de hardening completo.
- [ ] Nada instalado en el host y nada modificado de lo que ya funcionaba.

---

## S5 · Pulido (M4, opcional)

**Objetivo:** que el proyecto se vea como lo que el propietario quiere.

**Alcance**

- Estética definitiva del sitio y del panel (la idea: cyberpunk / TRON / Star Wars).
- Eslogan y textos de marca; contenido propio en lugar de seeds.
- Glosario ampliado, pulido del README y del diagrama.

**Criterio de salida**

- [ ] El sitio y el panel con la identidad visual definitiva.
- [ ] README final y ADRs cerrados.

**Nota:** nada de S1–S4 depende de esta sesión. Si el tiempo aprieta, el proyecto es entregable al cerrar S4.

---

## Cómo se retoma si una sesión se corta

1. Abrir Claude Code en la carpeta del proyecto.
2. Pegar el prompt de la sesión en curso (ver `docs/PROMPTS_SESIONES.md`).
3. El agente lee `docs/ESTADO.md`, ve qué quedó «EN CURSO» y lo retoma desde ahí.

Si `ESTADO.md` no está claro o contradice el repositorio, **eso es un bug del proceso**: se corrige el documento antes de seguir.
