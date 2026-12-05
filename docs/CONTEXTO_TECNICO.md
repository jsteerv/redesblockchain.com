# Contexto técnico — redesblockchain.com

## 0. La KB del servidor: solo lectura

**Ubicación: `/home/phantom/Sync/KB`** (usuario `phantom` en el VPS). Es la base de conocimiento del servidor: documenta qué hay instalado, cómo se opera y qué convenciones rigen.

**Reglas (del propietario, 2026-12-03):**

1. **La KB es de solo lectura.** Sirve para obtener información contextual del servidor. **Nada de lo que se haga con este proyecto se registra en la KB.**
2. Se lee para **saber qué hay ya instalado y reutilizable**, y así optimizar el uso de recursos.
3. **Este proyecto es efímero**: no tiene importancia para el servidor a largo plazo. Por eso la KB **no** tiene precedencia sobre el PRD: es contexto, no una norma que haya que cumplir. (Donde sí hay norma dura son las reglas del punto 4.)
4. **Reglas duras, en este orden:**
   - **No instalar nada nuevo.**
   - Usar **estrictamente lo necesario que ya existe**: Caddy, PostgreSQL y Docker.
   - **Nunca modificar lo que ya existe y funciona** en el VPS.
   - Cero escrituras en la KB.

**Qué extraer de la KB:** qué servicios están instalados y cómo se despliegan; cómo se accede a PostgreSQL; convenciones del host (proxy inverso, certificados, systemd, backups, puertos); si hay algún broker de mensajería ya disponible; y qué reglas o límites rigen allí.

**Si algo de la KB choca con el PRD:** este proyecto es efímero y no puede romper nada que ya funciona. Lo que exista y sirva se reutiliza; lo que no sirva se ignora y se anota como discarded en el PRD. Lo único que se toca, y solo con autorización explícita del propietario, es añadir (no modificar) una base de datos y sus roles, y una entrada de sitio en el Caddy existente.

## 1. Lo que se sabe

- **Dominio:** www.redesblockchain.com. El DNS está gestionado por **Cloudflare** (panel de la cuenta del propietario).
- **Servidor:** VPS privado del propietario, con acceso por SSH. Aloja otros servicios: tratarlo como **entorno compartido y de producción**.
- **Base de datos:** hay un PostgreSQL instalado en el VPS (versión y forma de instalación por detectar). **No se instala ni se administra otra base de datos en el host.**
- **Contenedores:** Docker es el mecanismo de ejecución de la aplicación (decisión D4). En el host no se instalan paquetes: Java, Maven y Node se compilan dentro de la imagen.
- **Proxy:** el servidor ya tiene **Caddy**; se reutiliza el Caddy del host en lugar de levantar otro (ver §6).
- **Agente:** Claude Code se ejecuta en el propio VPS, dentro de la carpeta del proyecto, sobre el entorno donde la aplicación quedará funcionando.
- **Sin staging** (decisión D5): la aplicación es temporal y efímera; hay un solo entorno.
- **Sin correo** (decisión D7): el formulario de contacto y el alta de newsletter se guardan en la base de datos y se ven en el panel. No hay SMTP, ni outbox de correo, ni proveedor.

## 2. Lo que hay que detectar (preflight)

Antes del preflight: **lee `/home/phantom/Sync/KB`** (solo lectura). Es la vía rápida para saber qué hay instalado. El preflight confirma con comandos de solo lectura lo que la KB dice, y detecta lo que la KB no cubre.

| Qué | Por qué importa |
|---|---|
| SO y versión, CPU, RAM, disco | Tamaño de la imagen, límites de la JVM, y si Docker Compose tiene recursos |
| Docker y Docker Compose; versión | Es la base de todo el despliegue |
| **Caddy del host**: versión, dónde está su `Caddyfile`, qué dominios sirve ya, cómo se recarga | Se reutiliza; **no se levanta un segundo proxy** ni se sobrescribe el archivo existente |
| Puertos 80/443 y si Caddy los tiene tomados | El sitio entra por el Caddy existente |
| PostgreSQL: versión, instalación, host, puerto, autenticación | Conectar la app y crear base de datos + roles del proyecto |
| **¿Hay algún broker de mensajería ya instalado?** (RabbitMQ, Redis, NATS…) | Si no hay, la mensajería del MVP es el patrón outbox sobre PostgreSQL y **no se instala nada** |
| systemd y cron | Servicio de la app y copias de seguridad (sin tocar los cron existentes) |
| Acceso saliente a GitHub, GHCR y Maven Central | Descarga de dependencias e imágenes |
| Contenido actual en www | Está vacío (decisión D6), pero conviene confirmarlo |

### Comandos de preflight (solo lectura)

Adaptar a la distribución detectada. No ejecutes `cat` sobre archivos que puedan contener secretos (`.env`, configs de proxy con tokens, claves privadas). **No escribas nada en `/home/phantom/Sync/KB`.**

```bash
cat /etc/os-release; uname -a; nproc; free -h; df -h /
docker --version; docker compose version
docker ps --format 'table {{.Names}}\t{{.Image}}\t{{.Ports}}'
ss -tlnp | head -40
psql --version; sudo -n -u postgres psql -Atc "select version();" 2>&1
sudo -n -u postgres psql -Atc "select datname from pg_database where not datistemplate;" 2>&1
systemctl list-units --type=service --state=running --no-pager | grep -Ei 'postgres|caddy|nginx|apache|docker|rabbit|redis|nats'
caddy version 2>&1; systemctl cat caddy 2>&1 | head -30
ls -la /etc/caddy 2>&1
curl -sI https://www.redesblockchain.com | head -20
```

**Resultado:** volcar lo encontrado en `docs/PREFLIGHT.md`, sin secretos y sin datos identificativos del servidor (el repositorio es público). Lo que no se pueda detectar se pregunta.

## 3. Restricciones de diseño

- **Un solo contenedor de aplicación** (`app`): Spring Boot + la SPA compilada. Nada más se levanta en el host.
- **Caddy:** el del host. La app se publica **solo en loopback** (`127.0.0.1:8090`), de modo que el Caddy del host la enruta ahí y no es accesible desde fuera. El `Caddyfile` del proyecto (`infra/Caddyfile`) es un **fragmento para añadir**, no un archivo que se copie encima del existente.
  - *Detalle que importa:* en el compose, el puerto debe publicarse con `ports: - "127.0.0.1:8090:8080"`. Con `expose` (solo red de contenedores) el Caddy del host no llegaría a la aplicación y el sitio devolvería 502.
  - *Puerto:* el 8080 del host está ocupado por otro servicio; el 8090 se eligió por estar libre. Ver `docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md`.
- **Mensajería:** patrón outbox transaccional sobre PostgreSQL (la tabla `outbox_event` ya está en el esquema). **No se levanta un broker nuevo.** Si el preflight detecta un broker ya instalado, se documenta y se evalúa; se usa solo si aporta al MVP.
- **Memoria:** límite de 768 MB en `app`; la JVM usa `-XX:MaxRAMPercentage=75`.
- **Base de datos:** base `redesblockchain` y roles `rbc_app` (solo DML; sin permisos de escritura sobre `audit_log` y `article_revision`) y `rbc_migrator` (DDL para Flyway). La aplicación nunca usa el superusuario. Crear base y roles es **añadir**, no modificar el servicio existente: se hace con el owner's OK.
- **Copias de seguridad:** `pg_dump` solo de la base del proyecto, antes de cada migración y cada noche; retención de 14 días. No se tocan los cron del host: se usa `cron` del contenedor o una tarea propia documentada.
- **Secretos:** en `.env` (permisos 600), fuera del repositorio.
- **Contenedor:** usuario no root, sin modo privilegiado, healthcheck.

## 4. Variables de entorno (solo nombres)

| Variable | Uso |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `APP_BASE_URL` | URL pública (URL canónica y metadatos) |
| `DB_URL` · `DB_APP_USER` · `DB_APP_PASSWORD` | Conexión de la aplicación (rol DML) |
| `DB_MIGRATION_USER` · `DB_MIGRATION_PASSWORD` | Flyway (rol DDL) |
| `MEDIA_DIR` | Directorio de medios (volumen persistente) |
| `ADMIN_EMAIL` · `ADMIN_PASSWORD` | Administrador inicial (contraseña aleatoria mostrada una sola vez) |

*Sin broker en el MVP: no hay variables de mensajería. El preflight encontró un Redis en el host; no se usa (ver `docs/adr/0004-ajustes-de-despliegue-tras-el-preflight.md`).*

## 5. Entornos

| Entorno | Dónde | Base de datos | URL |
|---|---|---|---|
| local | docker compose (perfil `local`) | PostgreSQL en contenedor | http://localhost:8080 |
| producción | VPS | `redesblockchain` en el PostgreSQL del host | www.redesblockchain.com |

**No hay staging.** El sitio es temporal y su contenido se reescribirá pronto.

## 6. Cloudflare + Caddy (el del host)

```mermaid
flowchart LR
  U[Visitante] --> CF[Cloudflare<br/>proxy + CDN + TLS] --> C[Caddy del host<br/>TLS + headers] --> A[app:127.0.0.1:8080]
```

- En el panel de Cloudflare: registro **A** `www` → IP del VPS, **proxy activado** (nube naranja); CNAME `@` → `www`, proxy activado.
- SSL/TLS: modo **Full (strict)**. Caddy emite el certificado del origen con TLS automático.
- Si Let's Encrypt no puede emitir el certificado porque Cloudflare proxya el dominio, usar un **certificado de origen de Cloudflare** (panel → SSL/TLS → Origin Server); la alternativa está en `infra/Caddyfile`.
- **El bloque de sitio se añade al `Caddyfile` existente del host**, nunca se sobrescribe. El agente prepara el fragmento exacto (`infra/Caddyfile`) y **el propietario lo aplica** o lo autoriza de forma explícita; después, recarga de Caddy (`systemctl reload caddy`) solo con permiso.
- Cloudflare necesita apuntar al 443 del host, que es el que ya usa el Caddy existente.

## 7. Checklist antes de publicar en www

- [ ] HTTPS con redirección desde HTTP; HSTS, CSP, `X-Content-Type-Options`, política de frame.
- [ ] Cookies HttpOnly, Secure y SameSite; CSRF activo en las operaciones que cambian estado.
- [ ] Contraseñas con hash; usuario inicial con contraseña aleatoria mostrada una sola vez.
- [ ] Límite de tasa en login.
- [ ] Validación y tamaño máximo en subidas; los medios se sirven desde una ruta no ejecutable.
- [ ] Dependencias sin vulnerabilidades conocidas (escáner en CI).
- [ ] Copia de seguridad automática y restauración probada.
- [ ] Actuator: solo `health`; bloqueado en Caddy para IPs externas.
- [ ] Rollback probado: volver a la imagen anterior.
- [ ] **Nada instalado en el host y nada modificado de lo que ya funcionaba.**
