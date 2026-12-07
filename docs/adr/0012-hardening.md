# ADR 0012 — Hardening: cabeceras, CSP, límites de tasa y Actuator

**Estado:** aceptada · **Fecha:** 2026-12-07 · **Sesión:** S5

## Contexto

El criterio de salida de M3 pide el checklist de hardening completo: cabeceras, CSP,
límites de tasa, validación de subidas, medios fuera de rutas ejecutables y Actuator
restringido. S2 y S3 dejaron la base (sesión con cookie `HttpOnly`, CSRF, bcrypt con
coste 12, bloqueo de cuenta, límite de tasa del login) y S5 añade lo que afecta al
sitio público, que es lo que se va a exponer en `www`.

## Decisión

### La CSP no permite estilos ni scripts en línea

```
default-src 'self'; img-src 'self'; style-src 'self'; script-src 'self';
object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'
```

Las plantillas de Thymeleaf y la SPA no llevan estilos ni scripts en línea, así que no
hace falta `'unsafe-inline'`. Un test lo comprueba en cada página: si alguien añade un
`style=` o un script embebido, el build falla en lugar de romper la página en
producción. `base-uri` y `form-action` evitan que un HTML inyectado reescriba la base
de las URL o envíe un formulario a otro sitio.

Se añade `Permissions-Policy` para las APIs del navegador que el sitio no usa (cámara,
micrófono, geolocalización y pagos).

### Cada cabecera se pone en un sitio

La aplicación pone la CSP, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` y
`Permissions-Policy`, y hay tests que lo comprueban. El snippet `(security)` del Caddy
del host pone HSTS, `Referrer-Policy` y `nosniff`; no se duplican en la aplicación.

El snippet del host fija `X-Frame-Options: SAMEORIGIN`, que pisa el `DENY` de la
aplicación. El fragmento del sitio lo vuelve a fijar a `DENY`, y `X-Robots-Tag: noindex`
en `/admin` y `/api`. Se comprueba con `curl` al desplegar.

### Los límites de tasa son por IP y viven en memoria

| Operación | Límite | Ventana |
|---|---|---|
| Login fallido | 10 por IP | 1 minuto |
| Mensaje de contacto | 3 por IP | 10 minutos |
| Alta de newsletter | 5 por IP | 10 minutos |
| Visitas a un artículo | 20 por IP y artículo | 1 minuto |
| Búsqueda | 30 por IP | 1 minuto |

Todos usan `LimitadorDeVentana`, una ventana deslizante en memoria. Es suficiente
porque hay un solo contenedor, y evita escribir una fila por cada petición rechazada.
Se pierde al reiniciar y no se comparte entre instancias: es un límite de seguridad,
no de exactitud.

### El límite de tasa necesita la IP real

La aplicación usa `forward-headers-strategy: framework`, así que cree en
`X-Forwarded-For`. Detrás de Cloudflare, el Caddy del host tiene que pasar la IP del
cliente y no la del nodo de Cloudflare, y solo cuando la conexión viene de Cloudflare;
si no, el límite se aplica por nodo y un atacante podría falsear la cabecera. Se
resuelve en el fragmento de Caddy con `trusted_proxies` (bloque 4).

### Las subidas siguen una lista blanca de formatos

Solo PNG, JPEG y WebP, comprobados por la firma del archivo; el nombre lo genera el
servidor; 5 MB como máximo. Los archivos viven en un volumen fuera del jar y de los
recursos estáticos, y solo se sirven los que están registrados, con `nosniff`. El
almacén comprueba que la ruta no se salga del directorio: hay un test para la clave con
`..` y para la clave absoluta.

### Actuator expone solo `health`

`health` es público porque lo usa el health check del contenedor, y no muestra
detalles. Todo lo demás bajo `/actuator` exige sesión de ADMIN, y el Caddy del host
devuelve 404 desde fuera.

### Los logs no llevan datos personales

El aviso de creación del ADMIN ya no imprime su correo. Los mensajes de contacto y los
correos de newsletter no llegan a los logs ni al registro de auditoría.

## Alternativas descartadas

- **CSP con nonce o hashes:** sirve para permitir código en línea; aquí no hay.
- **Límite de tasa en Caddy:** la compilación estándar de Caddy no trae módulo de
  límite de tasa, y añadir uno significa cambiar el Caddy del host, que es intocable.
- **Contador compartido en Redis:** el proyecto no usa Redis y hay una sola instancia.
- **HSTS en la aplicación:** ya lo pone el snippet del host; duplicarlo no aporta.

## Consecuencias

- Cualquier estilo o script en línea futuro romperá la página: el test de cabeceras y
  la revisión visual lo detectan antes de publicar.
- Los límites se reinician al reiniciar el contenedor. Si el sitio llegara a tener más
  de una instancia, cada una contaría por su lado.
- El login y los formularios devuelven 429 cuando se supera el límite; el sitio
  público muestra su página de error.
