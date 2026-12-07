# Operación — redesblockchain.com

> Cómo se despliega, cómo se vuelve atrás, cómo se copian y se restauran los datos y qué
> hay que tocar (y qué no) en el servidor. Las decisiones están en `docs/adr/0013` y
> `docs/adr/0014`.

## 1. Qué hay en producción

```
Internet → Cloudflare (DNS, proxy, CDN) → Caddy del host (TLS) → rbc-app en 127.0.0.1:8090 → PostgreSQL del host
```

| Pieza | Dónde | Nota |
|---|---|---|
| Aplicación | Contenedor `rbc-app` | Imagen de GHCR (`latest` o el SHA del commit). Incluye la SPA del panel |
| Base de datos | PostgreSQL del host | Base `redesblockchain`, migraciones con Flyway al arrancar |
| Medios | Volumen Docker `media` | Imágenes subidas al panel; no están en la base de datos |
| Proxy | Caddy del host | El bloque del sitio es `infra/Caddyfile`, añadido al final del Caddyfile del host |
| DNS y CDN | Cloudflare | Lo configura el propietario |

Rutas públicas: `/` (sitio), `/contacto`, `/admin` (panel) y `/api/v1` (API del panel).
`/actuator/*` devuelve 404 desde fuera.

## 2. Desplegar una versión nueva

Solo se despliega lo que está en `main`. La imagen la construye y publica el CI.

```bash
cd ~/Webs/redesblockchain.com
git pull --ff-only

# 1. Copia de seguridad previa
tools/backup.sh

# 2. La imagen nueva y el contenedor
docker compose -f docker-compose.yml -f docker-compose.vps.yml pull
docker compose -f docker-compose.yml -f docker-compose.vps.yml up -d --no-build

# 3. Comprobar
python3 tools/health_check.py --url http://127.0.0.1:8090/actuator/health
docker compose -f docker-compose.yml -f docker-compose.vps.yml logs -f app
```

**Las dos `-f` son obligatorias.** Sin `docker-compose.vps.yml`, la aplicación usa la red
del compose base, no llega al PostgreSQL del host y sustituye al contenedor de
producción. El nombre del servicio es obligatorio si se usa un perfil.

Flyway aplica las migraciones al arrancar. Si una falla, la aplicación no arranca: se
corrige con una migración nueva, nunca editando una ya aplicada.

## 3. Volver atrás (rollback)

```bash
# A la imagen de un commit anterior (el SHA completo, tal como lo publica el CI)
tools/rollback.sh <sha-del-commit>
docker inspect rbc-app --format '{{.State.Health.Status}}'

# De vuelta a la última versión
docker compose -f docker-compose.yml -f docker-compose.vps.yml pull
docker compose -f docker-compose.yml -f docker-compose.vps.yml up -d --no-build
```

El script escribe `.rollback.yml` (ignorado por git) y no toca `docker-compose.vps.yml`.
El rollback devuelve la aplicación, no la base de datos: si el problema está en los datos,
hay que restaurar una copia (§5).

## 4. Copias de seguridad

```bash
tools/backup.sh                     # a mano
tools/verificar_restauracion.sh     # prueba de restauración de la última copia
```

- **Qué:** la base de datos (formato `custom`, con propietarios y permisos) y el volumen
  de medios.
- **Dónde:** `~/rbc-backups`, con permisos 700. Los nombres llevan la fecha en UTC:
  `rbc-redesblockchain-AAAAMMDD-HHMM.dump` y `rbc-media-AAAAMMDD-HHMM.tar.gz`.
- **Cuándo:** todos los días a las 03:00, con cron:

  ```
  0 3 * * * /home/phantom/Webs/redesblockchain.com/tools/backup.sh >> /home/phantom/rbc-backups/backup.log 2>&1
  ```

- **Retención:** las últimas 14 copias de cada tipo.
- **Credenciales:** ninguna. La base se copia por el socket local con el usuario del host
  (autenticación `peer`).

La primera copia se hace a mano: así existen el directorio y el log antes de que corra
cron. Las copias viven en el disco del servidor; no sobreviven a una pérdida del VPS.

## 5. Restaurar

### Prueba de restauración (no toca la base real)

`tools/verificar_restauracion.sh [ruta/al/dump]` restaura la copia en un PostgreSQL
efímero (perfil `restore` de Compose, datos en memoria), compara los recuentos con la base
del host y el listado de medios con el del volumen, y borra sus contenedores. Sale con
código distinto de cero si algo no coincide.

### Restauración real

La hace el propietario. Con la aplicación parada para que nadie escriba:

```bash
docker compose -f docker-compose.yml -f docker-compose.vps.yml stop app

pg_restore --clean --if-exists -d redesblockchain ~/rbc-backups/rbc-redesblockchain-AAAAMMDD-HHMM.dump

# Medios: se extrae la copia y se vuelca al volumen
mkdir -p /tmp/rbc-media-restaurado
tar -xzf ~/rbc-backups/rbc-media-AAAAMMDD-HHMM.tar.gz -C /tmp/rbc-media-restaurado
docker compose -f docker-compose.yml -f docker-compose.vps.yml cp /tmp/rbc-media-restaurado/media/. app:/var/lib/rbc/media/

docker compose -f docker-compose.yml -f docker-compose.vps.yml start app
```

## 6. Publicar en `www`

El Caddyfile del host se amplía, nunca se sobrescribe. El bloque del sitio es
`infra/Caddyfile`.

```bash
# 1. Copia del Caddyfile del host
sudo cp /etc/caddy/Caddyfile /etc/caddy/Caddyfile.bak-$(date -u +%Y%m%d-%H%M)

# 2. Añadir el bloque al final del archivo (con el editor)
sudo nano /etc/caddy/Caddyfile

# 3. Validar y recargar
sudo caddy validate --config /etc/caddy/Caddyfile
sudo systemctl reload caddy
```

Cloudflare (lo configura el propietario): registro `A` de `www` a la IP del VPS con el
proxy activo, `CNAME` de la raíz a `www` y modo SSL/TLS Full (strict).

Comprobaciones después de recargar:

```bash
curl -sI https://www.redesblockchain.com/ | grep -i -E "^(strict-transport|x-frame|x-content|content-security|permissions|referrer)"   # x-frame-options: DENY
curl -s -o /dev/null -w "%{http_code}\n" https://www.redesblockchain.com/actuator/health     # 404
curl -sI https://www.redesblockchain.com/admin | grep -i x-robots-tag                           # noindex
```

## 7. Checklist de hardening

| Medida | Dónde | Cómo se comprueba |
|---|---|---|
| CSP sin `unsafe-inline`, `frame-ancestors`, `form-action` | `SecurityConfig` | `CabecerasSeguridadTest` y revisión visual |
| `X-Frame-Options: DENY` | Aplicación y fragmento de Caddy | `curl -I` |
| HSTS, `nosniff`, `Referrer-Policy` | Snippet `(security)` del host | `curl -I` |
| `Permissions-Policy` | `SecurityConfig` | `CabecerasSeguridadTest` |
| `X-Robots-Tag: noindex` en `/admin` y `/api` | Fragmento de Caddy | `curl -I` |
| CSRF en todo lo que cambia estado | `SecurityConfig` | `FormulariosPublicosTest`, `CsrfSpaTest` |
| Límite de tasa por IP (login, contacto, newsletter, visitas, búsqueda) | `LimitadorDeVentana` | Tests de cada módulo |
| IP real del visitante | Fragmento de Caddy (`CF-Connecting-IP`) | Revisión del fragmento |
| Subidas: lista blanca por firma, 5 MB, nombre del servidor | `MediaService`, `AlmacenEnDisco` | `MediosApiTest`, `AlmacenEnDiscoTest` |
| Medios fuera de rutas ejecutables, servidos con `nosniff` | Volumen `media` y `MediosPublicosController` | `MediosApiTest` |
| Actuator: solo `health`; 404 desde fuera | `application.yml`, `SecurityConfig`, Caddy | `HealthEndpointTest`, `curl` |
| Logs sin datos personales | Aplicación | Revisión de código |
| Copia de seguridad y restauración probada | `tools/backup.sh`, `tools/verificar_restauracion.sh` | §4 |
| Rollback por imagen | `tools/rollback.sh` | §3 |

## 8. Lo que no se toca

- El Caddyfile del host: solo se añade el bloque del sitio, con copia previa, validación y
  recarga. Lo aplica el propietario.
- El firewall, systemd, los certificados y el DNS de Cloudflare.
- Las bases de datos y los roles del host: el proyecto solo usa la base y los roles que se
  crearon en S0.
- El `.env` del proyecto: contiene secretos y solo lo maneja el propietario.
- La base de conocimiento del servidor (`/home/phantom/Sync/KB`): es de solo lectura.
