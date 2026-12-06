---
name: verificar-sitio
description: Revisión visual del sitio público desplegado con agent-browser (Vercel Labs). Úsala antes de cerrar cualquier sesión que haya tocado el sitio —vistas, CSS, controladores o migraciones con contenido— y cuando el propietario pida comprobar el sitio, hacer capturas o pasar una auditoría de accesibilidad.
---

# Verificar el sitio con agent-browser

Comprueba el sitio **como lo ve un visitante**: capturas que hay que mirar, errores de
consola y auditoría de accesibilidad. El HTML que devuelve `curl` no sustituye a mirar
las capturas.

## Requisitos

- La aplicación desplegada y sana en `http://127.0.0.1:8090` (`/actuator/health` → `UP`).
- `agent-browser` instalado en el VPS (ya lo está). Su guía completa:
  `agent-browser skills get core --full`.

## Por qué estos parámetros

- **Sesión con nombre.** La sesión por defecto se comparte con otros agentes de la máquina.
- **`--no-sandbox`.** En este Ubuntu 24.04 Chrome no arranca con su sandbox (AppArmor
  restringe los user namespaces). No se cambia nada del host para evitarlo.
- **`--allowed-domains 127.0.0.1`.** El navegador solo visita el sitio propio.

## Pasos

```bash
S="$(agent-browser session id --scope worktree --prefix rbc)"; AB="agent-browser --session $S"
$AB --allowed-domains 127.0.0.1 --args "--no-sandbox" open http://127.0.0.1:8090/
$AB set viewport 1280 900
```

1. Recorre las páginas: `/`, `/articulos`, un artículo, `/glosario`, `/devlog`,
   `/acerca-de`, `/buscar?q=…` y una ruta inexistente. En al menos una, llega con clics
   en el menú; y usa el formulario de búsqueda (rellenar el campo y pulsar Intro).
2. Después de cada navegación: `wait --load load` y
   `screenshot --full /tmp/rbc-capturas/<nombre>.png`.
3. Repite la portada y un artículo en móvil (`set viewport 390 844`) y una página en
   modo oscuro (`set media dark`; después, `set media light`).
4. Comprueba `errors`, `console` y el desbordamiento horizontal:
   `eval 'document.documentElement.scrollWidth + "x" + document.documentElement.clientWidth'`
   (los dos números deben coincidir).
5. Auditoría de accesibilidad de cada página: `a11y <url> --json`. El número de
   infracciones tiene que ser cero.
6. **Mira cada captura** con la herramienta de lectura de imágenes. Un marco en blanco
   o un pie a media altura son fallos.
7. Cierra la sesión: `$AB close`.

## Qué se considera un fallo

- Errores de página o de consola, peticiones fallidas, desbordamiento horizontal.
- Infracciones de accesibilidad (axe-core).
- Un segundo `h1` en la página, encabezados fuera de orden, pie de página que no llega
  al fondo, texto que se sale de su contenedor.

## Resultado

Se anota en la bitácora de la sesión: qué se revisó, qué se encontró y qué se corrigió.
Si hay hallazgos, se corrigen antes de cerrar la sesión.
