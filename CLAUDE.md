# CLAUDE.md — redesblockchain.com

> Este archivo lo carga Claude Code **automáticamente al iniciar cualquier sesión** en esta carpeta.
> Es la pieza que evita perder el contexto entre sesiones: aquí están las reglas permanentes y los punteros a todo lo demás.
> **Lo que no esté en un archivo del repositorio, no existe** para la sesión siguiente.

## 1. Qué es este proyecto

Sitio de contenidos sobre blockchain con panel de administración. Monolito modular:

- `backend/` — Spring Boot 3 (Java 21), Spring MVC + Thymeleaf, Spring Data JPA, Flyway, PostgreSQL, Spring Security, Actuator, OpenAPI
- `frontend/` — React + TypeScript (Vite), panel en `/admin`, compilado dentro del jar
- `tools/` — utilidades Python
- `infra/Caddyfile` — **fragmento** de sitio para el Caddy del host (no se copia encima)

## 2. Documentos que mandan (leer en este orden)

| Archivo | Para qué |
|---|---|
| `docs/PRD.md` | Alcance del MVP, hitos, decisiones D1–D12 |
| `docs/ESTANDARES.md` | Reglas de ingeniería **vinculantes** + protocolo de sesiones |
| `docs/CONTEXTO_TECNICO.md` | Servidor, KB, preflight, restricciones |
| `docs/COBERTURA_REQUISITOS.md` | Requisito → evidencia en el código |
| `docs/SESIONES.md` | Plan de sesiones: qué hace cada una y qué deja listo |
| `docs/CONTENIDO.md` | **DevLog y Acerca de:** formato, reglas de escritura y guía de entrevista |
| `docs/ESTADO.md` | **Dónde estamos ahora mismo** (única fuente de verdad) |
| `docs/BITACORA.md` | Historial técnico de sesiones (solo se añade) |
| `docs/PREFLIGHT.md` | Hechos del servidor (se escribe una vez, en S0) |
| `docs/adr/` | Decisiones de arquitectura |

## 3. Reglas duras del servidor (no negociables)

1. **No instalar nada nuevo** en el host: ni paquetes, ni servicios, ni brokers de mensajería.
2. **Usar solo lo que ya existe y hace falta:** Caddy, PostgreSQL y Docker.
3. **Nunca modificar lo que ya existe y funciona** en el VPS. El `Caddyfile` del host se **amplía** con el fragmento de `infra/Caddyfile`; la base de datos del host solo recibe una base y dos roles nuevos, con autorización del propietario.
4. **La KB del servidor (`/home/phantom/Sync/KB`) es de solo lectura.** Se consulta para saber qué hay instalado y reutilizable. **Nada de este proyecto se registra en la KB**, ni siquiera en modo autónomo.
5. El proyecto es **efímero**: añade (contenedor, red, volumen, base de datos, entrada de sitio) y nunca resta ni altera.
6. Nada se publica en `www` sin aprobación del propietario. Copia de seguridad antes de cada migración en producción.

## 4. Autonomía

- Hasta cerrar **M0** (sesión S0): pedir confirmación antes de cualquier acción.
- Al cerrar M0, avisar al propietario de que ya puede pasar a modo autónomo (`claude --dangerously-skip-permissions`) y de qué queda fuera del perímetro seguro.
- En modo autónomo la autonomía se confina a **lo que vive dentro de Docker**. Fuera de Docker (Caddy del host, systemd, firewall, DNS, cron, certificados, otras bases de datos, paquetes del sistema): confirmación explícita, comando por comando.

## 5. Cómo se trabaja

- **Una sesión = un objetivo del plan** (`docs/SESIONES.md`). No se mezclan hitos.
- Pasos pequeños: una tarea → tests → commit. Rama por funcionalidad y PR; no integrar sin revisión del propietario.
- Conventional Commits. `main` siempre desplegable (trunk-based).
- **Filosofía 80/20:** el 20 % del esfuerzo que da el 80 % del resultado. Si algo del PRD no aporta al objetivo, se propone quitarlo en vez de construirlo.
- Explicar cada decisión relevante en ≤ 10 líneas: qué se eligió, qué se descartó y por qué. Cuando el propietario pida «explícame», explicarlo como en una pizarra, para que pueda defenderlo.
- Preguntar ante la ambigüedad en vez de suponer, sobre todo en infraestructura, datos y borrado de información.

## 6. Comandos habituales

```bash
# Backend
cd backend && mvn -B verify              # compila, tests, ArchUnit, cobertura
cd backend && mvn spring-boot:run        # arranque local

# Frontend
cd frontend && npm install && npm run build
cd frontend && npm run dev               # http://localhost:5173/admin

# Contenedores
docker compose up -d --build
docker compose logs -f app
docker compose --profile local up -d     # con PostgreSQL propio, solo desarrollo

# Utilidades
python3 tools/health_check.py --url http://localhost:8080/actuator/health
python3 tools/seed_content.py > seed.json
```

## 7. Ritual de inicio de sesión (obligatorio)

1. Leer `docs/ESTADO.md` completo: dice dónde quedó la sesión anterior, qué está en curso y qué está bloqueado.
2. Leer la sección de la sesión de hoy en `docs/SESIONES.md`.
3. Si `docs/ESTADO.md` marca un **bloqueo pendiente de decisión del propietario**, preguntar antes de escribir código.
4. Confirmar al propietario: «Retomo en S{n}: {objetivo}. Lo pendiente según ESTADO.md es {…}».

## 8. Ritual de cierre de sesión (obligatorio)

Antes de dar una sesión por terminada:

1. **Actualizar `docs/ESTADO.md`** — sesión, hito, qué quedó hecho, qué quedó a medias, bloqueos, decisiones pendientes y la **primera acción de la próxima sesión**.
2. **Añadir una entrada a `docs/BITACORA.md`** — fecha, sesión, resumen, commits/PRs, incidencias.
3. **Escribir la entrada del DevLog** de esta sesión (desde S1, cuando el sitio existe) con el formato y las reglas de `docs/CONTENIDO.md` §1. Es la versión legible de la bitácora: primera persona, concisa, con fecha de ejecución y los pasos realizados. Sin métricas inventadas.
4. Si se decidió algo relevante → ADR en `docs/adr/`.
5. Si cambió el alcance o una decisión del PRD → actualizar `docs/PRD.md` y `docs/COBERTURA_REQUISITOS.md`.
6. Commit y push: `docs: cerrar sesion S{n} con estado actualizado`.
7. Mostrar al propietario el **prompt de la próxima sesión** (está en `docs/PROMPTS_SESIONES.md`).

**Regla de oro:** si la sesión se interrumpe a mitad, `docs/ESTADO.md` debe reflejarlo. Se actualiza **en cada punto de control**, no solo al final: escribe «EN CURSO: {tarea}» al empezar algo que no se termina en el acto.

**Sobre las dos páginas de presentación:** el DevLog y el «Acerca de» son contenido público del sitio. Nunca mencionan la empresa, la vacante ni el proceso de selección, y no llevan métricas que no se hayan medido.

## 9. Resumen de la KB del servidor

> Escrito en S0 tras leer `/home/phantom/Sync/KB` (solo lectura). Si una sesión posterior necesita un dato del servidor que no esté aquí, vuelve a leer la KB: **no lo supongas**. Los hechos comprobados están en `docs/PREFLIGHT.md`; las decisiones que se tomaron a partir de ellos, en `docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md`.

**Qué hay instalado** (datos de `docs/PREFLIGHT.md`, 2026-12-05)

- Un solo VPS de producción, Ubuntu 24.04, 6 núcleos, 11 GiB de RAM. Aloja otros servicios: es un entorno compartido.
- **Caddy 2.11.2** (systemd) como único proxy inverso, en los puertos 80 y 443. Configuración en `/etc/caddy/Caddyfile`.
- **PostgreSQL 18.3** (systemd): una sola instancia para todas las bases. El usuario `phantom` es superusuario.
- **Redis 7** (systemd), descrito como caché, almacén de sesiones y broker. **Este proyecto no lo usa.**
- **Docker 29.4.2** con Compose v5.1.3. El usuario `phantom` está en el grupo `docker`.
- Tailscale para SSH y para la red privada. No hay ZRAM.

**Cómo se opera el servidor**

- SSH solo por Tailscale. Firewall UFW: solo 80 y 443 son públicos.
- Los backends se enlazan a `127.0.0.1`; el proxy los enruta desde ahí.
- Todo bloque de sitio del Caddy importa el snippet `(security)`.
- El `Caddyfile` lo modifica el propietario: se prepara el cambio, se valida y se le pide.
- Los secretos del servidor viven en un gestor centralizado. **Este proyecto usa `.env` con permisos 600**, por decisión del propietario.
- Los contenedores llevan límite de memoria, rotación de logs (10 MB × 3) y `cap_drop: ALL`.

**Reglas de la KB que aquí no se siguen**

- La KB es contexto, no norma: el proyecto es efímero. Lo que estorbe se ignora y se anota en `docs/PREFLIGHT.md` §9.
- No se registra nada de este proyecto en la KB: ni inventario, ni puertos.
- `docker run` y `docker cp` están prohibidos en el servidor: se usa `docker compose`.
- pnpm y uv son los gestores de paquetes del host; aquí solo se compila dentro de la imagen Docker.

**Lo que no se copia aquí**

Las IPs, los dominios y servicios ajenos al proyecto y el listado de reglas del firewall. Están en la KB y en la versión detallada del preflight, que es solo local (rama `docs/s0-preflight-detallado`).
