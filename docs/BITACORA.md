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
