# Prompts de sesión

> Un bloque por sesión. **Se copia el bloque completo** y se pega como primer mensaje de Claude Code, con el cliente abierto en la carpeta del proyecto del VPS.
> El prompt de **S0** es `docs/PROMPT_INICIAL.md`.

Cada prompt es deliberadamente corto: el contexto ya vive en los archivos (`CLAUDE.md` se carga solo, `docs/ESTADO.md` dice dónde estamos). El prompt solo dice **qué sesión es**.

---

## S1 · Contenido, lectura pública y páginas de presentación

```
Retomamos el proyecto redesblockchain.com. Hoy es la sesión S1 (hito M1).

Lee primero docs/ESTADO.md y la sección S1 de docs/SESIONES.md, y confírmame
qué quedó pendiente de la sesión anterior antes de escribir código.

Objetivo: que el sitio público se vea con contenido real de ejemplo y con las
dos páginas de presentación en el menú.
Alcance: módulos content, taxonomy y media; migraciones Flyway y seeds (aplica
V2__devlog.sql); Thymeleaf (portada, listado, artículo, páginas, glosario);
búsqueda de texto completo con tsvector + GIN; sitemap.xml y robots.txt;
metadatos y Open Graph; menú con Artículos · Glosario · DevLog · Acerca de;
página DevLog que lista las entradas de devlog_entry (crea la de S0 a partir de
docs/BITACORA.md); página Acerca de con texto provisional marcado como tal;
tests de dominio e integración con Testcontainers.

El formato y las reglas de las dos páginas nuevas están en docs/CONTENIDO.md:
léelo antes de escribirlas.

Fuera de alcance: autenticación, panel, escritura desde la interfaz.

Reglas de siempre: las de CLAUDE.md (no instalar nada en el host, no modificar
lo que ya funciona, KB de solo lectura) y docs/ESTANDARES.md.

Al terminar, ejecuta el ritual de cierre de CLAUDE.md §8 —incluida la entrada
del DevLog— y muéstrame el prompt de la próxima sesión.
```

---

## S2 · Identidad y API del panel

```
Retomamos el proyecto redesblockchain.com. Hoy es la sesión S2 (hito M2a).

Lee primero docs/ESTADO.md y la sección S2 de docs/SESIONES.md, y confírmame
qué quedó pendiente antes de escribir código.

Objetivo: que el panel tenga autenticación con roles y una API bien definida.
Alcance: módulo users (sesión con cookie HttpOnly, CSRF, bcrypt, roles ADMIN
y EDITOR, límite de tasa, bloqueo temporal); API REST /api/v1 para contenido,
taxonomías, medios y entradas del DevLog, con DTO, validación, errores RFC 7807
y paginación; OpenAPI generado y publicado en CI; auditoría de acciones;
autorización comprobada en el servidor endpoint por endpoint; tests de
seguridad con MockMvc.

Fuera de alcance: la SPA del panel (es S3).

Reglas de siempre: las de CLAUDE.md y docs/ESTANDARES.md.

Al terminar, ritual de cierre de CLAUDE.md §8 y prompt de la próxima sesión.
```

---

## S3 · Panel en React + dominio financiero (mínimo demostrable)

```
Retomamos el proyecto redesblockchain.com. Hoy es la sesión S3 (hito M2b).

Lee primero docs/ESTADO.md y la sección S3 de docs/SESIONES.md, y confírmame
qué quedó pendiente antes de escribir código.

Objetivo: el hito que demuestra el proyecto — crear un artículo en el panel y
verlo publicado en el sitio.
Alcance: SPA React + TypeScript (login, listado con filtros, editor Markdown
con vista previa, subida de medios, dashboard); módulo savings (depósitos,
préstamos, tasa, amortización, colateral y liquidación — modelo de dominio, sin
integración con la cadena); patrón outbox sobre PostgreSQL con dispatcher
programado; flujo editorial BORRADOR → PUBLICADO → ARCHIVADO con revisiones;
Vitest para los flujos clave.

Al terminar, recuérdame que este es el punto en que el CV y la carta incorporan
la línea del proyecto personal, y que los avances posteriores no la modifican.

Reglas de siempre: las de CLAUDE.md y docs/ESTANDARES.md.

Cierre: ritual de CLAUDE.md §8 y prompt de la próxima sesión.
```

---

## S4 · Entrevista y página «Acerca de»

```
Retomamos el proyecto redesblockchain.com. Hoy es la sesión S4 (hito M2.5).

Lee primero docs/ESTADO.md, la sección S4 de docs/SESIONES.md y la guía de
docs/CONTENIDO.md §2.

Objetivo: que la página «Acerca de» diga quién soy, con mi voz.

Cómo: hazme la entrevista de docs/CONTENIDO.md en bloques de tres o cuatro
preguntas, esperando mis respuestas antes de seguir. No inventes ni adornes
nada: si una respuesta es escueta, no la completes. Después redacta un
borrador con la estructura recomendada (quién soy · por qué este proyecto ·
cómo trabajo · fuera del código), entre 150 y 300 palabras, en primera persona.

Muéstrame el borrador completo en texto plano y pídeme cambios. Publica la
página solo cuando yo diga que está bien.

De paso, revisa el DevLog acumulado: que cada entrada se lea bien, sea concisa
y no tenga métricas inventadas.

Regla que no se rompe: en ninguna de las dos páginas se menciona la empresa, la
vacante ni el proceso de selección.

Cierre: ritual de CLAUDE.md §8 y prompt de la próxima sesión.
```

---

## S5 · Operación y publicación

```
Retomamos el proyecto redesblockchain.com. Hoy es la sesión S5 (hito M3).

Lee primero docs/ESTADO.md y la sección S5 de docs/SESIONES.md, y confírmame
qué quedó pendiente antes de escribir código.

Objetivo: publicar en www y dejar la operación resuelta.
Alcance: métricas propias (visitas por artículo y día); contacto y newsletter
guardados en la base de datos (sin correo saliente); hardening (cabeceras, CSP,
límites de tasa, validación de subidas, medios fuera de rutas ejecutables,
Actuator restringido); copias de seguridad con pg_dump y una restauración
probada; despliegue real en el VPS.

Para el despliegue: el proxy es el Caddy del host. Prepara el fragmento de
infra/Caddyfile y el bloque de base de datos, y pídeme autorización explícita
antes de aplicarlos: el Caddyfile del host se amplía, nunca se sobrescribe,
y el DNS de Cloudflare lo configuro yo.

Nada se publica en www sin mi aprobación.

Reglas de siempre: las de CLAUDE.md y docs/ESTANDARES.md.

Cierre: ritual de CLAUDE.md §8 y prompt de la próxima sesión.
```

---

## S6 · Pulido (opcional)

```
Retomamos el proyecto redesblockchain.com. Hoy es la sesión S6 (hito M4).

Lee primero docs/ESTADO.md y la sección S6 de docs/SESIONES.md.

Objetivo: la identidad visual definitiva del sitio y del panel (dirección
cyberpunk / TRON / Star Wars), incluidas las páginas DevLog y Acerca de;
eslogan y textos de marca; contenido propio en lugar de seeds; glosario
ampliado; README final y ADRs cerrados.

Nada de las sesiones anteriores depende de esta: el proyecto ya es entregable.

Reglas de siempre: las de CLAUDE.md y docs/ESTANDARES.md.

Cierre: ritual de CLAUDE.md §8 y deja el proyecto cerrado.
```

---

## Prompt de recuperación (si una sesión se cortó a mitad)

```
Retomamos el proyecto redesblockchain.com. La sesión anterior se interrumpió.

Lee CLAUDE.md, docs/ESTADO.md y docs/BITACORA.md. Dime qué quedó EN CURSO,
qué commits hay sin integrar y si hay bloqueos pendientes de mi decisión.
No escribas código hasta que yo confirme por dónde seguimos.
```
