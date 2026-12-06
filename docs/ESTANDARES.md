# Estándares de ingeniería — vinculantes para el agente

## 0. Philosophy 80/20

Se implementa el **20 % del esfuerzo que produce el 80 % del resultado**. Antes de escribir una funcionalidad, el agente se pregunta: ¿esto aporta al objetivo (sitio funcionando + evidencia técnica)? Si no aporta, lo propone como fuera de alcance en lugar de construirlo. **Nada de sobreingeniería**: si una abstracción no tiene un segundo uso esperado, no se crea.

## 0.1 Protocolo de sesiones (vinculante)

La construcción se reparte en varias sesiones (S0–S6, ver `docs/SESIONES.md`). El contexto **no viaja en la conversación: viaja en los archivos**.

- **Al iniciar una sesión:** leer `docs/ESTADO.md` y la sección de la sesión en `docs/SESIONES.md`; confirmar al propietario qué se retoma. Si hay un bloqueo pendiente de su decisión, preguntar antes de escribir código.
- **Durante la sesión:** actualizar `docs/ESTADO.md` en cada punto de control («EN CURSO: …») cuando algo no se termina en el acto.
- **Al cerrar la sesión:** actualizar `docs/ESTADO.md` (hecho, en curso, pendiente, bloqueos, decisiones, **primera acción de la próxima sesión**), añadir entrada a `docs/BITACORA.md`, **escribir la entrada del DevLog** (formato y reglas en `docs/CONTENIDO.md`), escribir ADR si se decidió algo relevante, commit y push, y mostrar el prompt de la próxima sesión.
- **Nada importante vive solo en el chat.** Si una decisión, un bloqueo o un hallazgo no está en un archivo del repositorio, la sesión siguiente no lo sabe y se pierde.
- **Una sesión, un objetivo.** No se mezclan hitos; lo que se desvíe se anota en `ESTADO.md` como pendiente de la sesión que corresponda.
- **`docs/PREFLIGHT.md` se escribe una vez** (S0) y se reutiliza: no se re-descubre el servidor en cada sesión.
- **Plan antes de actuar.** Cada bloque de trabajo (una tarea, un PR, un despliegue) se presenta antes de ejecutarlo: qué se va a hacer, los comandos exactos, qué no hacen y el resultado esperado. Se espera el OK del propietario. Aprobado el plan, el agente ejecuta sin volver a preguntar lo que está en el perímetro de autonomía de `CLAUDE.md` §4.3; fuera de él, confirmación explícita comando por comando.

## 0.2 Contenido de presentación: DevLog y «Acerca de»

Las dos páginas públicas del sitio están reguladas por `docs/CONTENIDO.md`. Reglas que no se rompen:

- Primera persona, voz del propietario; conciso y legible; valor sobre volumen.
- **Sin métricas que no se hayan medido** y sin resultados no verificados.
- **Nunca se menciona la empresa, la vacante ni el proceso de selección.** El sitio habla del proyecto y de su autor.
- El «Acerca de» se redacta a partir de la entrevista de S4: el agente pregunta, ordena y redacta; **no inventa ni adorna**, y publica solo con aprobación del propietario.

## 1. Regla general

Código, comentarios, documentación e interfaz **en español**. Nombres que digan la intención; funciones cortas; comentarios que expliquen el **porqué**, nunca que repitan el código.

## 2. Arquitectura

- **Módulos por funcionalidad**; dentro de cada uno, cuatro capas:
  - `api`: controladores, DTO, traducción de errores.
  - `application`: casos de uso y límite de transacción (`@Transactional`).
  - `domain`: modelo y reglas de negocio.
  - `infrastructure`: repositorios, seguridad, correo, almacenamiento, reloj.
- **Reglas verificadas con ArchUnit** (`ArchitectureTest`): si una regla nueva tiene valor, se escribe su test. Fallar ese test rompe el build.
  1. `domain` no depende de `api` ni de `infrastructure`.
  2. `domain` no depende de Spring.
  3. `api` no depende de `domain` (usa casos de uso, no entidades).
- **Puertos y adaptadores:** las dependencias externas (outbox, almacenamiento, reloj) son interfaces y se implementan en `infrastructure`.
- El reloj se inyecta (`Clock`): los tests fijan la hora sin esperas.

## 3. Java

- Java 21 LTS. Records para DTO y objetos valor. Clases de dominio `final`. Inyección por constructor, nunca `@Autowired` en campos.
- **Sin Lombok** (decisión D11): records y constructores explícitos.
- Excepciones de dominio tipadas, traducidas a `ProblemDetail` (RFC 7807) en un único `@RestControllerAdvice`.
- `Optional` para retornos ausentes; `null` nunca representa un valor de negocio.
- `java.time` en todo (`Instant` en dominio; zona horaria solo en presentación).
- Text blocks para consultas nativas; constantes con nombre para valores mágicos.

## 4. API

- REST; sustantivos en plural; kebab-case; versión en la ruta (`/api/v1`).
- DTO de entrada y de salida; nunca entidades. Mapeo manual.
- Validación con Jakarta Validation sobre los DTO; error 400 con detalle por campo.
- Errores RFC 7807: `type`, `title`, `status`, `detail`, `instance` y un código interno estable.
- Paginación por `page`/`size` con tamaño máximo.
- OpenAPI generado por springdoc.
- Las operaciones públicas sensibles (newsletter, contacto) son idempotentes o están protegidas contra repetición.

## 5. Persistencia

- **Flyway:** migraciones `V{n}__{descripcion}.sql`, siempre hacia adelante. Una migración ya aplicada no se edita.
- Nombres `snake_case`; clave primaria `id`; `created_at`, `updated_at` en las tablas editables.
- **Cada índice lleva un comentario en la migración** con la consulta que optimiza. Sin índices sin justificación.
- Transacciones en `application`; `readOnly` cuando corresponda; sin lazy loading fuera de transacción; sin N+1 (fetch join, `@EntityGraph` o proyecciones).
- JPA para comandos y consultas simples; **SQL nativo** para las consultas complejas (búsqueda, indicadores).
- Bloqueo optimista (`@Version`) en el contenido.
- Pool (HikariCP) dimensionado según el preflight; `statement_timeout` configurado.
- `audit_log` y `article_revision` son inmutables para el rol de la aplicación.

## 6. Testing

- **Pirámide:** unitarios (dominio y aplicación con Mockito), integración (repositorios y API con Testcontainers sobre PostgreSQL real), smoke end-to-end.
- Nombres `should…When…` en español: `shouldPublishArticleWhenTransitionIsValid`.
- **Cobertura:** JaCoCo sobre `domain` y `application`. Se exige cobertura de las reglas de negocio, no un porcentaje arbitrario; el umbral se fija en M0 y no se usa para rellenar tests.
- Todo bug se corrige junto con el test que lo reproduce.
- Sin `Thread.sleep`; el reloj se inyecta.
- SPA: Vitest para componentes y flujos clave (login, editor de artículos).
- **Verificación visual del sitio:** antes de cerrar una sesión que toque el sitio público se ejecuta la skill `verificar-sitio` (agent-browser): capturas revisadas, errores de consola y auditoría de accesibilidad. La comprobación del HTML con `curl` no la sustituye.

## 7. Frontend (panel SPA)

- TypeScript estricto; sin `any`; `noUnusedLocals` y `noUnusedParameters` activos.
- Estructura por funcionalidad (`src/pages`, `src/api.ts`); componentes pequeños.
- Cliente HTTP con `fetch` tipado; sin dependencias extra mientras la API sea pequeña.
- Accesibilidad: etiquetas, foco visible, navegación por teclado.
- **Estilo:** funcional y limpio en el MVP. La estética «cyberpunk / TRON / Star Wars» es **post-MVP** y no bloquea ninguna funcionalidad.

## 8. Git y entregas

- **Trunk-based:** `main` siempre desplegable; ramas cortas `feat/…`, `fix/…`, `chore/…`; PR con revisión del propietario; squash merge.
- **Conventional Commits:** `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `ci:`, `chore:`.
- Un commit = un paso coherente con los tests en verde. Nunca se sube código que no compila ni secretos.
- El PR describe qué y por qué, cómo probarlo y los riesgos.

## 9. Seguridad

- La autorización se comprueba en el servidor en cada endpoint, nunca solo en la SPA.
- Contraseñas con bcrypt (coste ≥ 12). Login con límite de tasa.
- Sesión con cookie HttpOnly, Secure y SameSite; CSRF en las operaciones que cambian estado; rotación del identificador al iniciar sesión.
- Entrada validada y salida escapada. Subidas con lista de tipos permitidos, tamaño máximo y nombre generado por el servidor.
- Secretos solo por variables de entorno.

## 10. Observabilidad y operación

- Logs estructurados (JSON en producción), sin datos personales, con identificador de petición.
- Actuator: `health` público; el resto restringido por red (Caddy lo bloquea).
- Migraciones automáticas al arrancar (tras la copia de seguridad en producción). Si una migración falla, la aplicación no arranca.
- Imagen inmutable por versión; rollback = volver a la imagen anterior.

## 11. Documentación

- **README:** qué es, cómo se ejecuta, cómo se prueba, cómo se despliega.
- **ADRs** en `docs/adr/` para las decisiones que se puedan discutir en una entrevista.
- `docs/COBERTURA_REQUISITOS.md` se mantiene al día: cada requisito, con su evidencia en el código.
- **El repositorio es público.** Los documentos se escriben para el lector externo: sin IPs, sin dominios ni servicios ajenos al proyecto, sin listados de firewall y sin credenciales. El detalle de infraestructura va a un archivo local ignorado por git (`docs/PREFLIGHT.local.md`).

## 12. Definition of done

**Por tarea**

- [ ] Criterios de aceptación cumplidos y tests nuevos en verde.
- [ ] Reglas de arquitectura en verde.
- [ ] Build local y CI en verde.
- [ ] ADR o documentación actualizados si cambia una decisión.
- [ ] PR revisado y aprobado por el propietario.
- [ ] Si toca el sitio público, `verificar-sitio` ejecutada y sin hallazgos abiertos.

**Por hito**

- [ ] Criterio de salida del PRD cumplido.
- [ ] Desplegado y verificado en el navegador.
- [ ] Explicación al propietario realizada y checklist de comprensión superado.

## 13. Checklist de comprensión (el propietario, al cerrar cada hito)

El propietario debe poder responder sin mirar el código:

1. ¿Por qué un monolito modular y no microservicios aquí?
2. ¿Dónde está la frontera de cada capa y qué regla la garantiza?
3. ¿Por qué esa consulta usa SQL nativo y no JPA?
4. ¿Cómo se garantiza que un artículo publicado no tenga el índice equivocado?
5. ¿Cómo está protegido el panel y cada una de sus operaciones?
6. ¿Qué haría si una migración falla en producción?
