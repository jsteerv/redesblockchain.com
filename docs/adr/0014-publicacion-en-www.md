# ADR 0014 — Publicación en `www`: Caddy del host y Cloudflare

**Estado:** aceptada · **Fecha:** 2026-12-07 · **Sesión:** S5

## Contexto

El criterio de salida de M3 es que `https://www.redesblockchain.com` la sirva la
aplicación. El DNS ya está en Cloudflare con el proxy activo y el modo SSL/TLS Full
(strict). El servidor tiene un Caddy que sirve otros dominios y no se puede sustituir ni
sobrescribir: el repositorio guarda un fragmento y el propietario lo aplica.

## Decisión

### La topología no añade piezas

```
Internet → Cloudflare (DNS, proxy, CDN) → Caddy del host (TLS) → app en 127.0.0.1:8090 → PostgreSQL del host
```

La aplicación sigue publicada solo en loopback. Cloudflare aporta DNS, CDN y el proxy; el
certificado del origen lo emite el Caddy del host.

### El fragmento se añade al final del Caddyfile del host

`infra/Caddyfile` es el bloque del sitio. Antes de aplicarlo se valida con
`caddy validate` y se recarga el servicio; el resto del archivo no se toca.

### La IP del visitante se toma de `CF-Connecting-IP`, solo desde Cloudflare

Con el proxy activo, la conexión que llega al Caddy viene de un nodo de Cloudflare y la
IP del visitante viaja en la cabecera `CF-Connecting-IP`. El fragmento tiene dos
`reverse_proxy`: el que atiende las peticiones cuyo origen está en los rangos de
Cloudflare reenvía esa cabecera como `X-Forwarded-For`, y el otro usa la IP de quien se
conecta y descarta la que traiga la petición.

Así la aplicación cuenta por visitante y no por nodo, y una conexión directa al origen
no puede falsear la cabecera. Los rangos son los que publica Cloudflare
(`https://www.cloudflare.com/ips/`) y hay que revisarlos si cambian.

No se usa `trusted_proxies` de Caddy: el fragmento no puede tocar la configuración global
del servidor, y el marcador `{client_ip}` depende de ella.

### Cabeceras y rutas

- Se importa el snippet `(security)` del host (HSTS, `nosniff`, `Referrer-Policy`, sin
  `Server`).
- El snippet fija `X-Frame-Options: SAMEORIGIN` con una operación diferida, que se
  aplica al escribir la respuesta y pisa el `DENY` de la aplicación. El fragmento lo
  vuelve a fijar a `DENY`, antes del `import` y también diferido (el prefijo `>`), para
  que se aplique el último; el proxy quita el de la aplicación para que la cabecera no
  llegue duplicada (Caddy añade las cabeceras del upstream a las suyas).

  La primera vez que se aplicó el fragmento, el `DENY` iba después del `import` y sin
  diferir: la respuesta salió con `SAMEORIGIN`. Se detectó al comprobar las cabeceras
  con `curl` y se corrigió antes de dar la sesión por cerrada. La protección real no
  depende de esta cabecera: la aplicación envía `frame-ancestors 'none'` en la CSP.
- `/admin` y `/api` llevan `X-Robots-Tag: noindex`.
- `/actuator/*` responde 404 desde fuera.

### El panel se publica

El propietario decidió el 2026-12-07 publicar `/admin` y `/api` en `www` con la contraseña
actual del ADMIN, que ya no es secreta. Es una decisión suya, anotada en `docs/ESTADO.md`
como pendiente de cambiar.

### La raíz del dominio redirige a `www`

El DNS de la raíz también apunta al servidor. Sin un bloque propio, el Caddy del host no
tiene certificado para `https://redesblockchain.com` y Cloudflare devuelve un 525. El
fragmento incluye un bloque que redirige la raíz a `www`.

El registro comodín `*.redesblockchain.com` también apunta al servidor. Los demás
subdominios no tienen certificado: Cloudflare devuelve un 525 y no se sirve contenido. No
se pide un certificado comodín (haría falta un token de Cloudflare en la configuración
global del Caddy del host, que no es del proyecto).

## Alternativas descartadas

- **Un segundo proxy (Nginx, Traefik) dentro de Compose:** el Caddy del host ya hace
  TLS, compresión y cabeceras.
- **Servir la aplicación en un puerto público:** sin proxy, el TLS y las cabeceras
  quedan en manos de la aplicación.
- **Certificado de origen de Cloudflare desde el principio:** solo hace falta si Let's
  Encrypt no puede emitir el del origen a través del proxy.
- **Sacar el panel de `www`:** el propietario quiere el panel publicado.

## Consecuencias

- El origen es accesible directamente por IP (el firewall del host abre 80 y 443). La
  separación de `X-Forwarded-For` por rangos es lo que evita que se falsee.
- Si Cloudflare cambia sus rangos, los límites de tasa dejan de contar por visitante
  hasta que se actualice el fragmento.
- El certificado del origen depende de que el puerto 80 siga llegando al Caddy del host.
- Un cambio en el Caddyfile del host afecta a los demás dominios que sirve: por eso se
  valida antes de recargar y se hace copia del archivo.
