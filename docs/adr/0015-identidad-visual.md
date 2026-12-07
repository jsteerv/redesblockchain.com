# ADR 0015 — Identidad visual: «TRON + HUD ámbar»

**Estado:** aceptada · **Fecha:** 2026-12-07 · **Sesión:** S6

## Contexto

El MVP se entregó con una hoja de estilos limpia y sin personalidad: tipografía del
sistema, modo claro y oscuro según la preferencia del visitante y tarjetas redondeadas.
El panel tenía otra hoja aparte con los mismos criterios. La sesión de pulido (S6) pide
la identidad definitiva del sitio y del panel, con la dirección «cyberpunk / TRON /
Star Wars» y las páginas DevLog y Acerca de incluidas.

La dirección es una inspiración, no una licencia: el sitio no usa logotipos, tipografías
ni textos de esas obras.

## Decisión

### Una sola dirección, oscura

- **Fondo negro azulado** (`#05070d`), **cian neón** (`#00e5ff`) como color principal y
  **ámbar** (`#ffb000`) para lo que debe destacar: etiquetas de sección, avisos y el
  foco del teclado. El error es rojo neón (`#ff5d73`).
- **La identidad es solo oscura.** Se declara con `color-scheme: dark` y no hay modo
  claro: mantener dos temas para una identidad que es oscura por definición duplica el
  trabajo y el resultado claro se parecería al del MVP.
- **El foco del teclado es ámbar en todo el sitio**, también sobre los botones cian, donde
  se dibuja por dentro porque el recorte del botón se come el contorno.
- El contraste se comprueba sobre el fondo: texto principal 16:1 y texto secundario 8:1.

### Tipografía autoalojada

| Familia | Para qué |
|---|---|
| Orbitron | Marca y titular de la portada |
| Rajdhani | Interfaz, navegación y encabezados |
| Exo 2 | Texto largo |
| JetBrains Mono | Metadatos, etiquetas y código |

Las cuatro se sirven desde `/fonts` (diez archivos `woff2`, subconjunto latino, unos
155 KB en total, licencia OFL 1.1). El sitio no depende de ningún CDN y la CSP no cambia:
`default-src 'self'` ya cubre las fuentes.

### Los elementos que dan la identidad

- **Portada:** un suelo de rejilla en perspectiva que se mueve hacia el visitante, con
  una línea de horizonte bajo los botones. Es la única animación del sitio y se apaga
  con `prefers-reduced-motion`.
- **Tarjetas y paneles:** la esquina superior derecha recortada en diagonal, con el
  borde repuesto sobre el corte y un brillo cian al pasar por encima.
- **Botones:** en paralelogramo, con texto en mayúsculas y tracking amplio.
- **DevLog:** una línea de tiempo vertical, con la sesión como distintivo ámbar.
- **Glosario:** agrupado por inicial, con un índice de letras.
- **«Acerca de»:** la fotografía va en un marco con las cuatro esquinas marcadas, como
  un visor.

### El panel comparte los tokens

`frontend/src/styles.css` repite las variables y las `@font-face` del sitio. La
duplicación es deliberada: la SPA se compila por separado y se sirve desde `/admin`, y
compartir una hoja de estilos entre dos compilaciones añadiría un paso de build para
ahorrar unas treinta líneas.

### Textos de marca

El nombre sigue siendo «Redes Blockchain» (D9 del PRD). El eslogan es **«La red,
explicada nodo a nodo»** y la descripción, «Artículos sobre protocolos, infraestructura,
seguridad y regulación de las redes blockchain».

## Alternativas consideradas

- **Mantener modo claro y oscuro:** coherente con el MVP, pero una identidad neón sobre
  fondo claro pierde lo que la hace reconocible. Se descarta por el coste y por el
  resultado.
- **Cargar las fuentes desde Google Fonts:** una dependencia externa y una petición a
  un tercero en cada visita, a cambio de no versionar 155 KB. Se descarta: el sitio ya
  sirve todo desde su propio origen.
- **Un framework de CSS (Tailwind, Bootstrap):** el sitio tiene pocas vistas y una
  identidad muy particular; un framework aporta utilidades que aquí no se usan y
  habría que sobrescribir.
- **Cyberpunk saturado (magenta y amarillo, con glitch):** más agresivo, pero el texto
  largo se lee peor y el glitch en un sitio de lectura cansa. Se elige la variante
  contenida.

## Consecuencias

- La revisión visual (`verificar-sitio`) sigue capturando en modo claro y en modo
  oscuro: las dos capturas muestran el mismo tema, y sirve para comprobar que nada
  depende de la preferencia del sistema.
- El titular de la portada es el eslogan; el nombre de la marca está en la cabecera, en
  la etiqueta de sección y en el pie.
- La paleta y las fuentes son las del sitio y las del panel: un cambio de identidad
  futuro toca las dos hojas de estilos.
