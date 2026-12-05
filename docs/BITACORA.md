# BITÁCORA — historial de sesiones

> **Solo se añade.** Una entrada por sesión, al cerrarla. Es la memoria de qué pasó y por qué.
> Para «dónde estamos ahora», ver `docs/ESTADO.md`.

---

## 2026-12-03 · Publicación del esqueleto (previa a S0)

**Qué se hizo**

- Se publicó el esqueleto del repositorio en `main`: 45 archivos (backend, frontend, tools, infra, docs, CI).
- Se añadió `.gitattributes` con `* text=auto eol=lf` para que el repositorio guarde LF (el despliegue es en Linux y un CRLF rompe los scripts).

**Incidencias**

- El primer CI quedó en rojo por dos errores del workflow: `mvn` se ejecutaba en la raíz (el `pom.xml` está en `backend/`) y `setup-node` pedía en caché un `frontend/package-lock.json` que no existe. Corregidos.
- El `COPY frontend/package.json frontend/package-lock.json*` del Dockerfile rompería el build de la imagen al no existir el lockfile: sustituido por el glob `frontend/package*.json`.

**Aprendizaje**

- El CI es parte del entregable: un workflow que nunca corrió es una hipótesis, no un hecho.

---

## 2026-12-04 · Segundo intento de CI (previa a S0)

**Qué se hizo**

- El job de **frontend** pasó a verde.
- El job de **backend** volvió a fallar, esta vez por un error de compilación en el código de ejemplo: `ArticleService.listPublished` llamaba a `findByStatusOrderByPublishedAtDesc(status, page, size)` cuando la firma del repositorio espera `(status, Pageable)`. Corregido usando `PageRequest.of(...)`, con tope de tamaño de página.

**Incidencias**

- Un `mvn -B verify` en local no era posible (esta máquina de trabajo no tiene Maven), así que el fallo solo se detectó en el runner. El CI es el primer verificador real del `pom.xml` y del `package.json`.

**Aprendizaje**

- Cuando no se puede compilar localmente, hay que revisar las firmas a mano antes de publicar: una llamada mal tipada cuesta una vuelta entera de CI.

---

## 2026-12-04 · Tercer intento de CI (previa a S0)

**Qué se hizo**

- El backend **compila** y `ArticleTest` pasa (3 tests). El fallo se había movido a `ArchitectureTest`.
- Causa: la regla `laApiSoloUsaCasosDeUso` no tenía ninguna clase que evaluar, porque la capa `api` (controladores) **no existe hasta S2**. ArchUnit falla por defecto cuando una regla no encuentra sujeto. Corregido con `.allowEmptyShould(true)`: la regla se activa sola cuando aparezca el primer controlador, sin dejar de exigir.
- Se añadió `.dockerignore` (contexto de build mínimo).
- Se quitó `mvn -B dependency:go-offline` del Dockerfile: goal propenso a fallar y sin beneficio en CI.

**Bugs encontrados de paso (no los había detectado el CI)**

- **Puerto de la app:** el compose usaba `expose: 8080` (solo red de contenedores), pero el Caddy **del host** apunta a `127.0.0.1:8080`. Con `expose` el sitio habría devuelto **502** en el despliegue (S4). Corregido a `ports: - "127.0.0.1:8080:8080"`.
- **`./mvnw` inexistente:** cuatro documentos invocaban un wrapper de Maven que nunca se creó. Corregidos a `mvn`, y el README ahora deja claro que en el VPS el camino es Docker (no se instala nada).

**Aprendizaje**

- Una regla de arquitectura que no puede evaluarse **no es una regla**: es un test que falla por una razón que no es un defecto del código. Hay que distinguir «la regla se viola» de «la regla no tiene sujeto».
- `expose` y `ports` no son intercambiables: `expose` no abre nada en el host. Cuando el proxy vive **fuera** del compose, hace falta `ports` en loopback.

---

## 2026-12-04 · Cuarto intento de CI — verde

**Qué se hizo**

- **CI en verde en `main`:** backend (compila + 6 tests, incluidas las 3 reglas de ArchUnit), frontend (build) e **imagen Docker publicada en GHCR** (primera vez que corría este job).
- El repositorio queda sincronizado y con el árbol limpio.

**Mejoras aplicadas al cerrar esta ronda**

- El job de la imagen ahora etiqueta también con el **SHA del commit**, además de `latest`. Sin eso, el punto «rollback probado» del checklist de despliegue no era implementable: no había forma de volver a una versión exacta.
- Se añadió `docker-compose.vps.yml`: override para desplegar en el VPS con la imagen ya construida (`pull` + `up -d --no-build`), sin compilar Maven ni npm en un servidor de producción. Encaja con la regla de optimizar recursos y con que el proyecto es efímero.

**Nota**

- La imagen de GHCR aparece en el perfil público del propietario. No contiene secretos: `.dockerignore` excluye `.env` y el Dockerfile solo copia `backend/` y `frontend/`.

**Aprendizaje**

- Un CI verde no significa que el entregable esté completo: el rollback y el modo de despliegue en el servidor son requisitos que el pipeline no verifica. Hay que revisar el checklist de operación contra lo que realmente existe.

---

## 2026-12-05 · Dos páginas de presentación (previa a S0)

**Qué se hizo**

- Se definieron las dos páginas públicas que el sitio debe tener, ambas en el menú principal:
  - **DevLog** — una entrada por sesión, con fecha de ejecución y los pasos realizados, concisa y legible. Es la versión presentable de la bitácora técnica.
  - **Acerca de** — la presentación personal del propietario, redactada a partir de una entrevista.
- `docs/CONTENIDO.md`: formato de las entradas, reglas de escritura y guía de la entrevista (13 preguntas en 4 bloques).
- `V2__devlog.sql`: tabla `devlog_entry` con índice parcial por fecha de publicación.
- El plan de sesiones pasó de seis a **siete**: la entrevista del «Acerca de» es la sesión **S4**, antes de publicar (la página personal debe existir cuando el sitio salga a `www`).

**Decisiones**

- El DevLog lo escribe **el agente al cerrar cada sesión**, como paso obligatorio del ritual de cierre. La primera entrada (S0) se crea en S1, cuando ya existe el sitio.
- El «Acerca de» lo redacta el agente tras entrevistar al propietario, y **se publica solo con su aprobación**. El agente no inventa ni adorna respuestas.
- Regla dura para ambas páginas: **no se menciona la empresa, la vacante ni el proceso de selección**, y no se publican métricas que no se hayan medido.

**Aprendizaje**

- Un sitio que se usa como pieza de presentación necesita contenido sobre el proceso y sobre la persona, no solo el producto. Y ese contenido, si se escribe a última hora, sale mal: la entrevista va en su propia sesión, antes de publicar.
