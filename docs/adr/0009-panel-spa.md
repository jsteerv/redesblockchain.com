# ADR 0009 — Panel SPA: vista previa en el servidor y login con respuesta JSON

**Estado:** aceptada · **Fecha:** 2026-12-06 · **Sesión:** S3

## Contexto

El esqueleto de S0 llamaba a rutas que no existían (`/api/v1/admin/articles`), enviaba
el login como JSON y no mandaba el token CSRF. La API de S2 usa `/api/v1/articulos`,
un login de formulario y una cookie `XSRF-TOKEN` que la SPA puede leer. S3 reescribe el
panel para que un artículo creado en él se vea publicado en el sitio.

## Decisión

### La vista previa la renderiza el servidor

`POST /api/v1/articulos/vista-previa` devuelve el HTML del Markdown con el mismo
`MarkdownRenderer` de las páginas públicas. La SPA lo inserta tal cual: el servidor
escapa el HTML crudo del Markdown y restringe los esquemas de los enlaces, así que el
resultado es seguro por construcción. La vista previa coincide con el artículo
publicado y el frontend no añade ninguna dependencia de Markdown.

### El login fallido responde JSON a quien lo pide

El login sigue siendo el formulario de Spring Security, pero el manejador de fallos
mira la cabecera `Accept`: la SPA recibe 401 (`CREDENCIALES_INVALIDAS`) o 423
(`CUENTA_BLOQUEADA`) con el formato de error del proyecto, y un navegador sin
JavaScript sigue recibiendo la redirección al formulario. Sin esto, un `fetch` que
sigue la redirección no puede distinguir un login correcto de uno fallido.

### El token CSRF se lee de la cookie en cada petición

La SPA pide `/api/v1/auth/csrf` al arrancar, que es lo que hace que el servidor ponga la
cookie, y añade su valor en `X-XSRF-TOKEN` en cada petición que cambia estado. Se lee de
la cookie y no se guarda en memoria porque el servidor la rota al iniciar sesión.

### El dashboard solo muestra lo que hay

`GET /api/v1/panel/resumen` devuelve el número de artículos de cada estado, los medios
subidos y los eventos del outbox por estado. No hay visitas: la tabla `page_view` está
vacía y no se enseña una cifra que no se ha medido.

### Las rutas del panel las sirve la aplicación

`/admin`, `/admin/login`, `/admin/articulos`, `/admin/articulos/nuevo`,
`/admin/articulos/{id}` y `/admin/medios` reenvían al `index.html` de la SPA. Las
páginas Thymeleaf provisionales de S2 se eliminan.

## Alternativas descartadas

- **Renderizar el Markdown en el cliente (marked, markdown-it):** dos renderizadores
  distintos pueden discrepar del sitio público, y el HTML habría que limpiarlo en el
  navegador.
- **Guardar el token CSRF en memoria:** se queda obsoleto tras el login.
- **Un login JSON a medida:** el filtro de Spring Security ya resuelve la sesión y su
  rotación; se decidió en S2 (ADR 0005).

## Consecuencias

- La vista previa tarda lo que tarda una petición (se pide 400 ms después de dejar de
  escribir).
- Los tests del frontend (Vitest) y el build se ejecutan solo en el CI: el host no tiene
  npm y no se instala nada. Sin `package-lock.json`, el CI y la imagen resuelven las
  versiones con `npm install`.
- El panel depende del JavaScript: sin él no hay forma de entrar.
