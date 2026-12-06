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
| `docs/PREFLIGHT.local.md` | Versión detallada del preflight. **Local, ignorado por git** |
| `docs/adr/` | Decisiones de arquitectura |

## 3. Reglas duras del servidor (no negociables)

1. **No instalar nada nuevo** en el host: ni paquetes, ni servicios, ni brokers de mensajería.
2. **Usar solo lo que ya existe y hace falta:** Caddy, PostgreSQL y Docker.
3. **Nunca modificar lo que ya existe y funciona** en el VPS. El `Caddyfile` del host se **amplía** con el fragmento de `infra/Caddyfile`; la base de datos del host solo recibe una base y dos roles nuevos, con autorización del propietario.
4. **La KB del servidor (`/home/phantom/Sync/KB`) es de solo lectura.** Se consulta para saber qué hay instalado y reutilizable. **Nada de este proyecto se registra en la KB**, ni siquiera en modo autónomo.
5. El proyecto es **efímero**: añade (contenedor, red, volumen, base de datos, entrada de sitio) y nunca resta ni altera.
6. Nada se publica en `www` sin aprobación del propietario. Copia de seguridad antes de cada migración en producción.
7. **El repositorio es público.** Los documentos se escriben para el lector externo: sin IPs, sin dominios ni servicios ajenos al proyecto, sin listados de firewall y sin credenciales. El detalle de infraestructura vive en `docs/PREFLIGHT.local.md`, ignorado por git.

## 4. Autonomía y aprobaciones

### 4.1 Plan antes de actuar

Cada bloque de trabajo (una tarea, un PR, un despliegue) se presenta antes de ejecutarlo: qué se va a hacer, los comandos exactos, qué no hacen y el resultado esperado. Se espera el OK del propietario.

Con el plan aprobado, el agente ejecuta sin volver a preguntar lo que el plan incluye y está en el perímetro de §4.3. Si hace falta algo que no estaba en el plan, se avisa con el mismo formato y se espera la aprobación.

### 4.2 Qué se ejecuta sin avisar (solo lectura)

`git status`, `log`, `diff`, `branch`, `fetch`, `ls-remote`; `gh pr list`, `run list`, `run view`, `run watch`; `docker ps`, `logs`, `inspect`; `docker compose config`, `ps`; `curl` al endpoint de salud; `dig`; leer archivos del proyecto; `SELECT` a la base del proyecto.

### 4.3 Perímetro: qué se ejecuta con el plan aprobado, sin volver a preguntar

- Contenedores, imágenes, volúmenes y red del proyecto (`docker compose pull`, `up`, `down`, `restart`).
- Archivos de la carpeta del proyecto.
- `git commit`, `git push` de una rama del proyecto y apertura de PR.

### 4.4 Qué necesita confirmación explícita, comando por comando

Todo lo que quede fuera de §4.3: el `Caddyfile` del host y su recarga, systemd, firewall, cron, certificados, DNS de Cloudflare, bases de datos y roles (incluidos los del proyecto), paquetes del sistema, y las operaciones de git o GitHub que no sean commit, push de rama o apertura de PR (por ejemplo `remote set-url`, borrar ramas, `rebase`, `reset`).

### 4.5 Lo que el agente nunca hace por su cuenta

- **Integrar en `main`**: el merge de un PR es la firma del propietario.
- **Escribir en la KB** (`/home/phantom/Sync/KB`).
- **Tocar secretos**: no lee ni escribe `.env`, claves SSH ni tokens, ni ejecuta comandos que los manejen. Los passwords los genera el propietario con `tools/preparar_entorno.sh`.
- **Cambiar credenciales** de `gh`, git o SSH.
- **Operaciones destructivas**: `git push --force`, `git reset --hard`, `git clean -fd`, `docker system prune`, borrar volúmenes con datos.
- **Instalar paquetes** en el host; `docker run` y `docker cp`.
- **Publicar en `www`**.

### 4.6 Si un permiso bloquea algo

No se busca otra forma de conseguir lo mismo. Se dice qué se intentó y por qué, y se le pide al propietario que lo ejecute o que autorice de forma explícita.

### 4.7 Comprobar antes de dar por hecho

Si el propietario dice que hizo algo (un merge, un push, un cambio de DNS), se verifica con un comando de solo lectura y se informa del resultado.

### 4.8 Modo autónomo

A partir del cierre de M0, el propietario puede usar `claude --dangerously-skip-permissions`. En ese modo el clasificador de permisos deja de actuar; las reglas de esta sección siguen siendo obligatorias.

## 5. Cómo se trabaja

- **Una sesión = un objetivo del plan** (`docs/SESIONES.md`). No se mezclan hitos.
- Pasos pequeños: una tarea → tests → commit. Rama por funcionalidad y PR; no integrar sin revisión del propietario.
- Conventional Commits. `main` siempre desplegable (trunk-based).
- **Filosofía 80/20:** el 20 % del esfuerzo que da el 80 % del resultado. Si algo del PRD no aporta al objetivo, se propone quitarlo en vez de construirlo.
- Explicar cada decisión relevante en ≤ 10 líneas: qué se eligió, qué se descartó y por qué. Cuando el propietario pida «explícame», explicarlo como en una pizarra, para que pueda defenderlo.
- Preguntar ante la ambigüedad en vez de suponer, sobre todo en infraestructura, datos y borrado de información.
- **Verificación visual (obligatoria).** Toda sesión que toque el sitio público termina con la skill `verificar-sitio` (agent-browser): capturas en escritorio, móvil y modo oscuro, errores de consola y auditoría de accesibilidad. El HTML que devuelve `curl` no la sustituye.

## 6. Comandos habituales

```bash
# Backend
cd backend && mvn -B verify              # compila, tests, ArchUnit, cobertura
cd backend && mvn spring-boot:run        # arranque local
# En el VPS no hay Maven (y no se instala): la suite corre en un contenedor.
# El nombre del servicio es obligatorio: sin él, Compose levanta también `app` y para el contenedor de producción.
docker compose --profile test up test --abort-on-container-exit --exit-code-from test

# Frontend
cd frontend && pnpm install && pnpm run build
cd frontend && pnpm run dev              # http://localhost:5173/admin

# Contenedores
docker compose up -d --build
docker compose logs -f app
docker compose --profile local up -d     # con PostgreSQL propio, solo desarrollo

# Utilidades
python3 tools/health_check.py --url http://localhost:8090/actuator/health
python3 tools/seed_content.py          # genera la migración de contenido de ejemplo (V3)

# Verificación visual del sitio desplegado: agent-browser ya está instalado en el VPS.
# Chrome no arranca con su sandbox en este host: --no-sandbox, y solo el sitio propio con --allowed-domains.
# Las capturas se leen con Read; la guía de uso está en `agent-browser skills get core --full`.
S="$(agent-browser session id --scope worktree --prefix rbc)"
agent-browser --session "$S" --allowed-domains 127.0.0.1 --args "--no-sandbox" open http://127.0.0.1:8090/
agent-browser --session "$S" screenshot /tmp/rbc-capturas/portada.png
agent-browser --session "$S" close

# GitHub: la variable GITHUB_TOKEN es de otra cuenta; el push va por SSH (alias github-jsteerv)
env -u GITHUB_TOKEN gh pr create --base main --head <rama> --title "…" --body-file <archivo>
```

**Trampas del entorno**

- La red `bridge` por defecto de Docker no admite los alias que añade Compose: en el VPS la app se engancha con `network_mode: bridge` (`docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md`).
- Testcontainers necesita la versión 1.21.4 o superior con Docker 29 (API mínima 1.40).
- El guardián de secretos del servidor bloquea comandos que tocan `.env` o `~/.ssh`: esos los ejecuta el propietario.
- `docker compose --profile X up` arranca **también los servicios sin perfil**. En el VPS, `app` sin el override `docker-compose.vps.yml` no llega al PostgreSQL del host y sustituye al contenedor de producción: usar siempre `-f docker-compose.yml -f docker-compose.vps.yml` para la app, y el nombre del servicio al usar un perfil.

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
8. Si la sesión tocó el sitio público, ejecutar la skill `verificar-sitio` y anotar el resultado en `docs/BITACORA.md`.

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

Las IPs, los dominios y servicios ajenos al proyecto y el listado de reglas del firewall. Están en la KB y en la versión detallada del preflight, que es solo local (`docs/PREFLIGHT.local.md`, ignorado por git).
