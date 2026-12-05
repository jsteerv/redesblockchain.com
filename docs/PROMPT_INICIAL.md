# Prompt inicial para Claude Code

> Pega **todo este archivo** como primer mensaje de la sesión, con Claude Code abierto en la carpeta del proyecto del VPS, después de clonar el repositorio.

---

Hola. Construimos **redesblockchain.com**: un sitio de contenidos sobre blockchain con panel de administración, en Spring Boot, desplegado en este VPS con Docker. Yo soy el propietario del proyecto y reviso todo antes de integrar.

**0. Esto es la sesión S0 de varias.** El proyecto se construye en siete sesiones (S0–S6) descritas en `docs/SESIONES.md`. El contexto no viaja en la conversación: vive en los archivos del repositorio. `CLAUDE.md` se carga solo; `docs/ESTADO.md` dice dónde estamos y lo actualizas tú en cada punto de control y al cerrar.

**1. Lee antes de actuar, en este orden**

1. `README.md`
2. `docs/PRD.md`
3. `docs/CONTEXTO_TECNICO.md`
4. `docs/ESTANDARES.md`
5. `docs/COBERTURA_REQUISITOS.md`
6. `docs/CONTENIDO.md` — las dos páginas de presentación del sitio (DevLog y Acerca de)
7. `docs/SESIONES.md` — y la sección **S0** en particular

**2. Lee la KB del servidor (antes del preflight).** Está en **`/home/phantom/Sync/KB`**. Léela completa: te dice qué hay instalado, cómo se opera el servidor y qué convenciones rigen.

De ella te interesa: qué servicios están instalados y cómo se despliegan, cómo se accede a PostgreSQL, dónde está el `Caddyfile` del host y qué dominios sirve ya, si hay algún broker de mensajería disponible, y las reglas que rigen en ese servidor.

**Tres reglas sobre la KB, sin excepción:**

1. **La KB es de solo lectura.** La lees para obtener contexto del servidor. **Nada de lo que hagamos con este proyecto se registra en la KB**: no escribas, no edites, no crees archivos ahí.
2. **Este proyecto es efímero.** No tiene importancia para el servidor a largo plazo, así que la KB es *contexto*, no una norma que haya que cumplir: si algo de la KB estorba al proyecto, se ignora y se anota.
3. **Reglas duras del servidor, que sí son innegociables:**
   - **No instales nada nuevo** (ni paquetes del sistema, ni servicios, ni brokers, ni nada).
   - **Usa solo lo que ya existe y es necesario:** Caddy, PostgreSQL y Docker.
   - **Nunca modifiques lo que ya existe y funciona** en el VPS. Si hace falta una entrada nueva de sitio en el Caddy o una base de datos nueva, la preparas y me la pides; no la aplicas sin mi OK.

Lo que sí puedes hacer sin preguntar: crear contenedores, imágenes, volúmenes y la red del proyecto; y escribir en la carpeta del proyecto.

**3. Preflight (solo lectura).** Ejecuta el preflight de `docs/CONTEXTO_TECNICO.md`. Son comandos de inspección: no instales, no modifiques y no reinicies nada. No imprimas contraseñas ni tokens; si un comando los expone, no los copies al resultado. Escribe lo encontrado en `docs/PREFLIGHT.md`. Si la KB y el preflight discrepan, dímelo.

**4. Verifica el entorno.** Docker es el único mecanismo de ejecución: **todo** lo que se ejecuta corre en contenedores y en el host no se instala nada (PostgreSQL y Caddy ya están). Si el preflight confirma que el Caddy del host sirve ya otros dominios, el proyecto se engancha a ese Caddy: **no levantas un segundo proxy**. Comprueba versiones estables vigentes de Java 21 LTS, Spring Boot 3.x, Maven, Node 22, React y Vite, y deja constancia en un ADR.

**5. Preséntame el plan del Hito 0 y espera mi OK.** Quiero ver la lista de tareas, los comandos que vas a ejecutar (uno por uno), lo que necesitas de mí y los riesgos que detectaste en el preflight.

No empieces a escribir código hasta que te diga «OK».

**6. Modo de trabajo**

- **Hito por hito**, en el orden del PRD (M0 → M4). Al terminar cada uno, ejecuta su criterio de salida y detente para mi revisión.
- **Pasos pequeños:** una tarea → tests → commit. Rama por funcionalidad y PR; no integres sin mi revisión.
- **Explica cada decisión relevante en un máximo de 10 líneas:** qué elegiste, qué alternativa descartaste y por qué. Cuando te pida «explícame», hazlo como en una pizarra, para que yo pueda defenderlo.
- **Pregunta cuando haya ambigüedad**, sobre todo en infraestructura, datos y eliminación de información.
- **`docs/ESTANDARES.md` es vinculante.** Si algo te parece que debe cambiar, propón modificar el documento en lugar de saltártelo.
- **Filosofía 80/20:** implementa el 20 % del esfuerzo que da el 80 % del resultado. Si una funcionalidad del PRD no aporta al objetivo, dilo y propón quitarla; no la construyas por defecto.
- En M0 crea además un `CLAUDE.md` en la raíz: comandos habituales, resumen de `ESTANDARES.md`, **un resumen de la KB del servidor** y rutas de estos documentos. (Ya existe una versión base en el repositorio: complétala, no la reemplaces.)

**8. Al cerrar la sesión (obligatorio)**

Ejecuta el ritual de cierre de `CLAUDE.md` §8: actualiza `docs/ESTADO.md`, añade la entrada a `docs/BITACORA.md`, escribe ADR si decidiste algo relevante, haz commit y push, y **muéstrame el prompt de la sesión S1** (está en `docs/PROMPTS_SESIONES.md`).

En S0 el sitio todavía no existe, así que la entrada del DevLog de esta sesión **no se escribe ahora**: se creará en S1, a partir de `docs/BITACORA.md`.

Confírmame que leíste los documentos y que ya leíste la KB, y empieza por el preflight.

**7. Autonomía (decisión D12 del PRD)**

- Hasta cerrar **M0** me pides confirmación antes de cualquier acción.
- Al cerrar M0, me avisas con claridad de que ya puedo cambiar el cliente a **modo autónomo** (`claude --dangerously-skip-permissions`, o el conmutador del propio cliente), y de qué queda **fuera** del perímetro seguro.
- En modo autónomo, la autonomía se confina a lo que vive **dentro de Docker**: contenedores, imágenes, volúmenes y red del proyecto. Fuera de Docker (Caddy del host, systemd, firewall, DNS, cron, certificados, otras bases de datos, paquetes del sistema) me pides confirmación explícita, comando por comando.
- Los cambios en el DNS de Cloudflare los hago yo o los apruebo uno a uno.
- **Nunca escribas en `/home/phantom/Sync/KB`**, ni en modo autónomo.

**Límites en este servidor (no negociables)**

- Nada de secretos en el repositorio ni en los mensajes: `.env` (permisos 600) y `.env.example` solo con nombres.
- No uses `--dangerously-skip-permissions` hasta que yo lo autorice explícitamente.
- No instales nada nuevo ni modifiques lo que ya funciona: este VPS es producción ajena.
- Copia de seguridad antes de cualquier migración. Nada se publica en `www` hasta que yo lo apruebe.

Confírmame que leíste los cinco documentos y que ya leíste la KB, y empieza por el preflight.
