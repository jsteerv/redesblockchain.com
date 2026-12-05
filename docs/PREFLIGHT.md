# Preflight del VPS — sesión S0

> Hechos del servidor comprobados el **2026-12-05** con comandos de solo lectura.
> Se escribe una vez (S0) y se reutiliza en las sesiones siguientes (`docs/ESTANDARES.md` §0.1).
> **Sin secretos ni datos identificativos:** no se copiaron contraseñas, hashes ni tokens, y no se
> publican las IPs del servidor, los dominios y servicios ajenos a este proyecto ni el listado
> de reglas del firewall. La versión detallada es de uso interno del propietario:
> `docs/PREFLIGHT.local.md`, ignorado por git.

## Resumen

- El servidor ya tiene lo que el proyecto necesita: **Caddy 2.11.2**, **PostgreSQL 18.3** y **Docker 29.4.2** con Compose v5.1.3. No hay que instalar nada.
- **El puerto `127.0.0.1:8080` está ocupado** por otro servicio del host. La aplicación debe publicarse en otro puerto de loopback.
- **El dominio no está en Cloudflare:** `www.redesblockchain.com` y `redesblockchain.com` están aparcados en el registrador. No bloquea M0; sí bloquea la publicación (S5).
- **Hay un broker instalado** (Redis 7). Se mantiene el patrón outbox sobre PostgreSQL; no se usa (§8).
- La imagen del proyecto ya existe en GHCR y se descarga sin problema.

## 1. Sistema

| Dato | Valor |
|---|---|
| Host | `timberwolf` (usuario `phantom`) |
| SO | Ubuntu 24.04.4 LTS (Noble) |
| Kernel | 6.8.0-147-generic, x86_64 |
| CPU | 6 núcleos |
| RAM | 11 GiB (4,6 usados; 7,0 disponibles) |
| Swap | 4 GiB en `/swapfile` (2 GiB en uso). **No hay ZRAM activo** |
| Disco `/` | 193 GB, 109 GB usados, 85 GB libres (57 %) |
| Zona horaria | America/Bogota (UTC−5) |

La IP pública del servidor está en la KB; no se copia aquí.

## 2. Docker

| Dato | Valor |
|---|---|
| Docker | 29.4.2 |
| Docker Compose | v5.1.3 |
| Contenedores en marcha | Los de otros servicios del host (ninguno del proyecto) |
| Redes | Ocho redes bridge: `bridge` (172.17.0.0/16) y siete redes propias de otros servicios (172.18.0.0/16 … 172.24.0.0/16) |
| Imagen del proyecto | `ghcr.io/jsteerv/redesblockchain.com:latest` — linux/amd64, 132 MB, usuario no root `rbc`, creada el 2026-12-05 |

Una red bridge nueva del proyecto recibiría la siguiente subred libre (**172.25.0.0/16**), cuyo
gateway **no** está en `listen_addresses` de PostgreSQL (§4 y §6).

## 3. Caddy (el del host)

| Dato | Valor |
|---|---|
| Versión | v2.11.2 (`/usr/bin/caddy`) |
| Servicio | `caddy.service` (systemd), `User=caddy` |
| Configuración | `/etc/caddy/Caddyfile` (root:root, 0644) + cinco copias de seguridad |
| Puertos | 80 y 443 (única entrada pública) |
| API de administración | `127.0.0.1:2019` |

**Dominios que sirve hoy:** diez, todos ajenos a este proyecto (tres públicos y siete solo VPN,
que responden 410 desde internet). No se listan. **No existe ningún bloque para `redesblockchain.com`.**

**Convenciones del host que afectan al proyecto:**

- Todo bloque de sitio **importa el snippet `(security)`** (HSTS, `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, oculta `Server`).
- Todos los backends se enlazan a `127.0.0.1`.

## 4. PostgreSQL (el del host)

| Dato | Valor |
|---|---|
| Versión | 18.3 (Ubuntu 18.3-1.pgdg24.04+1) |
| Servicio | `postgresql@18-main` (systemd), puerto 5432 |
| `listen_addresses` | `127.0.0.1`, la IP de Tailscale del host y los gateways de las redes Docker `172.17.0.1` … `172.23.0.1` |
| Autenticación (`pg_hba.conf`) | SCRAM-SHA-256 desde `127.0.0.1/32`, `::1/128`, la red de Tailscale y `172.16.0.0/12` (Docker); `peer` en local |
| Bases y roles | Seis bases y siete roles, de otros servicios (no se listan) |
| Del proyecto | **No existe** la base `redesblockchain` ni los roles `rbc_app` / `rbc_migrator` |

Según la KB, `phantom` es superusuario de PostgreSQL. Crear la base y los roles del proyecto es
**añadir** (no modifica nada existente) y requiere el OK del propietario.

## 5. Broker de mensajería

- **Redis 7** en `127.0.0.1:6379` (responde `PONG`); también escucha en los gateways de tres redes Docker. La KB lo describe como «caché, almacén de sesiones y **broker de mensajes**».
- No hay RabbitMQ, NATS ni Kafka.

## 6. Red y firewall

- **UFW activo.** Solo los puertos 80 y 443 son públicos; el resto están restringidos a la interfaz de Tailscale o a subredes de Docker concretas.
- **PostgreSQL desde Docker:** el 5432 solo se permite desde `172.17.0.0/16` (la red `bridge` por defecto). El resto de subredes Docker no tiene regla.
- **Puertos de loopback ocupados:** el 8080 y una docena más, de otros servicios. **Libres en el rango 8080–8100:** 8081–8098.

**Consecuencia para el diseño:** un contenedor en una red bridge propia (172.25.0.0/16) no puede
llegar al PostgreSQL del host sin tocar el firewall: el gateway de esa red no está en
`listen_addresses` y UFW solo abre el 5432 a `172.17.0.0/16`. Debe comprobarse empíricamente
antes de fijar el diseño (ver el plan del Hito 0).

## 7. Salida a Internet y dominio

| Destino | Resultado |
|---|---|
| `github.com` | 200 |
| `ghcr.io` | 405 en la raíz (normal: la API exige autenticación); la imagen del proyecto se descarga |
| `repo.maven.apache.org` | 200 |
| `registry.npmjs.org` | 200 |
| `http://www.redesblockchain.com` | 301 (redirección del aparcamiento) |
| `https://www.redesblockchain.com` | sin respuesta |

**DNS del dominio:** `www.redesblockchain.com` y el ápice resuelven a una página de aparcamiento
del registrador. **El dominio no está en Cloudflare y no apunta a este VPS.**

## 8. Discrepancias

**Entre la KB y el preflight**

| # | La KB dice | El preflight muestra |
|---|---|---|
| 1 | ZRAM de 5,8 GB con prioridad 100 | No hay ZRAM; solo `/swapfile` de 4 GB |
| 2 | Cuatro bases de datos y cuatro roles (sin los del sistema) | Hay una base y dos roles más, de otros servicios |
| 3 | Un bloque de sitio huérfano en el Caddyfile | El Caddyfile actual no lo tiene |

**Entre los documentos del proyecto y el preflight**

| # | Los documentos dicen | El preflight muestra | Efecto |
|---|---|---|---|
| 4 | La app se publica en `127.0.0.1:8080` | El 8080 lo ocupa otro servicio | Hay que cambiar el puerto (**decidido: 8090**) |
| 5 | El DNS está gestionado por Cloudflare | El dominio está aparcado | No bloquea M0; el propietario debe moverlo antes de S5 |
| 6 | «Sin broker de mensajería» | Hay Redis, que la KB describe como broker | Se mantiene outbox; Redis no se usa (regla dura: solo Caddy, PostgreSQL y Docker) |
| 7 | `.env.example` y `application.yml` sin broker | Quedan variables `RABBITMQ_*` y `spring.rabbitmq` | Limpieza en M0 |
| 8 | `infra/Caddyfile` define sus propias cabeceras | El host exige `import security` en cada sitio | El fragmento debe importar el snippet |

## 9. Convenciones de la KB que este proyecto no sigue (y por qué)

La KB es contexto, no norma (`docs/CONTEXTO_TECNICO.md` §0). Reglas del servidor que se ignoran
por decisión del propietario o porque estorban al proyecto:

- **Secretos en un gestor centralizado** (KB) → este proyecto usa `.env` con permisos 600, como fijó el propietario.
- **pnpm y uv obligatorios** (KB) → la compilación ocurre dentro de la imagen Docker con `npm` y Maven; no se instala nada en el host.
- **Directorio `~/Work/` para proyectos propios** (KB) → el proyecto vive en `~/Webs/redesblockchain.com`.
- **Registrar el servicio en el inventario y en el registro de puertos de la KB** → prohibido por la regla de solo lectura.

Sí se adoptan, porque son baratas y compatibles con el proyecto: límite de memoria del
contenedor (ya está: 768 MB), rotación de logs (10 MB × 3) y `cap_drop: ALL`.

## 10. Comandos ejecutados

Todos de solo lectura, salvo el último, que descarga una imagen (la del proyecto) para comprobar
el acceso a GHCR:

```bash
cat /etc/os-release; uname -a; nproc; free -h; df -h /; swapon --show; zramctl; date
docker --version; docker compose version
docker ps; docker network ls; docker network inspect <red>
ss -tlnp
systemctl list-units --type=service --state=running
psql --version
sudo -n -u postgres psql -Atc "select version();"
sudo -n -u postgres psql -Atc "select datname from pg_database where not datistemplate;"
sudo -n -u postgres psql -Atc "select rolname from pg_roles where rolname not like 'pg_%';"
sudo -n -u postgres psql -Atc "show listen_addresses;"; sudo -n -u postgres psql -Atc "show port;"
sudo -n cat /etc/postgresql/18/main/pg_hba.conf
caddy version; systemctl cat caddy; ls -la /etc/caddy; sudo -n cat /etc/caddy/Caddyfile
sudo -n ufw status numbered
redis-cli ping
curl -sI https://github.com https://ghcr.io/v2/ https://repo.maven.apache.org/maven2/ https://registry.npmjs.org/
curl -sI http://www.redesblockchain.com; dig +short NS redesblockchain.com; dig +short A www.redesblockchain.com
gh run list --limit 5
docker pull ghcr.io/jsteerv/redesblockchain.com:latest
```

No se detectó nada pendiente de comprobación. Lo que no se pudo verificar sin actuar: la
conectividad de un contenedor del proyecto con el PostgreSQL del host (§6).
