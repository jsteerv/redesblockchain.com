# ADR 0005 — Identidad del panel y contrato de la API

**Estado:** aceptada · **Fecha:** 2026-12-05 · **Sesión:** S2

## Contexto

En S2 el panel necesita saber quién entra y con qué permisos, y una API que la SPA
de S3 pueda consumir. El esqueleto traía una `SecurityConfig` a medias: formulario
de login apuntando a una página que no existía, bcrypt con el coste por defecto (10),
cookie de sesión sin `Secure` ni `SameSite`, y la UI de Swagger cayendo en la regla
`GET /**` → `permitAll`. El esquema de la base ya tenía `app_user`, `role`,
`user_role` y `audit_log`, pero la tabla `role` estaba vacía y el rol de la
aplicación podía modificar y borrar los rastros de auditoría.

## Decisión

### Login por formulario, con páginas provisionales

El login es un POST de formulario a `/api/v1/auth/login` (el filtro de Spring
Security) y el logout un POST a `/api/v1/auth/logout`. Hasta que llegue la SPA de
S3, `/admin/login` y `/admin` son páginas Thymeleaf mínimas: sin ellas, «login y
logout funcionan» no se puede comprobar en un navegador.

### Límite de tasa por IP en memoria y bloqueo por cuenta en la base de datos

- **Por cuenta:** cinco fallos seguidos bloquean al usuario 15 minutos
  (`failed_attempts` y `locked_until`, con el reloj inyectado). Al expirar el
  bloqueo, el contador vuelve a cero.
- **Por IP:** diez fallos en un minuto hacen que la IP reciba un 429 con
  `Retry-After` sin llegar a comprobar la contraseña, de modo que no puede bloquear
  cuentas ajenas.

El límite por IP vive en memoria y cuenta también los intentos contra correos que
no existen. La IP es la que resuelve Tomcat con `X-Forwarded-For` del proxy: solo
es fiable si la aplicación se expone únicamente a través del Caddy del host, que es
lo que hace el despliegue.

### Un solo proveedor de autenticación

`AutenticacionProvider` extiende el proveedor de Spring Security y le añade las
reglas anteriores. Al existir un `AuthenticationManager` y un `UserDetailsService`
propios, Spring Boot deja de crear el usuario por defecto.

### El primer ADMIN viene del entorno

Al arrancar, si no hay ningún ADMIN, se crea con `ADMIN_EMAIL` y `ADMIN_PASSWORD`.
No hay correo de recuperación (decisión D7): sin ese usuario nadie podría entrar.
La contraseña inicial la pone el propietario en el archivo de entorno; la
aplicación avisa en el log si es más corta de lo recomendado.

### La autorización se comprueba dos veces, en el servidor

1. En la cadena de filtros, por ruta: `/api/**` exige sesión; `/api/v1/usuarios/**`
   y `/api/v1/auditoria/**` exigen ADMIN.
2. En cada controlador, con `@PreAuthorize`: `hasAnyRole('ADMIN','EDITOR')` para
   contenido, y `hasRole('ADMIN')` para borrar taxonomías.

`AutorizacionApiTest` recorre las 32 rutas de la API y comprueba los tres casos:
sin sesión, con rol insuficiente y con rol suficiente.

### Los DTO de entrada viven en `application`, con Jakarta Validation

El controlador los recibe con `@Valid` y los pasa al caso de uso. Así hay un solo
DTO por operación (no uno en la API y otro en la aplicación) y la API sigue sin
conocer las entidades, que es lo que verifica ArchUnit.

### RFC 7807 también para 401, 403, CSRF y rutas inexistentes

`GlobalExceptionHandler` traduce las excepciones de los controladores. Los rechazos
de la cadena de filtros (sin sesión, sin permiso, sin CSRF) los responde
`ManejadorSeguridadProblemDetail`. Y `ApiExceptionResolver` responde a lo que falla
antes de llegar a un controlador (ruta que no existe, tipo de contenido no admitido),
para que la API no devuelva ni una redirección al login ni la página de error del
contenedor.

### Auditoría en la misma transacción, e inmutable

`shared/audit` registra quién hizo qué y cómo quedó el recurso. `registrar` exige
que ya haya una transacción abierta (`Propagation.MANDATORY`): si la acción se
revierte, el rastro también. La migración V6 revoca `UPDATE` y `DELETE` sobre
`audit_log` y `article_revision` al rol de la aplicación, que solo puede añadir.

### OpenAPI acotado a la API y publicado por el CI

`springdoc.paths-to-match: /api/v1/**` deja fuera del contrato las rutas del sitio
público. `OpenApiTest` vuelca el JSON a `target/openapi.json` y el workflow lo sube
como artefacto de cada build.

### Medios: solo lectura en S2

La API lista y devuelve los metadatos de `media_asset`. La subida llega con la SPA
de S3; hasta entonces no hay forma de registrar un medio, y un POST a
`/api/v1/medios` responde 404. Spring MVC 6.2 trata un método no admitido como una
ruta sin controlador, así que no hay un 405 que formatear.

## Alternativas consideradas

- **Login JSON con `AuthenticationManager` desde un controlador:** daría 401 y 200
  con JSON, pero hay que montar a mano la rotación del identificador de sesión y el
  guardado del contexto; el filtro de Spring Security ya lo hace y la SPA de S3
  puede consumir el mismo endpoint.
- **Bucket4j o Redis para el límite de tasa:** una dependencia nueva o un servicio
  compartido con otros para un único contenedor. La ventana en memoria basta; si
  algún día hubiera varias instancias, habría que moverlo a la base de datos.
- **Contadores de intentos en los eventos de éxito y de fallo de Spring Security:**
  no llevan la contraseña, pero el límite por IP necesita la petición; el proveedor
  lo tiene todo en el mismo sitio.
- **Un controlador comodín `/**` para las rutas de /api que no existen:** da el
  mismo 404 que el resolvedor, pero añade un controlador falso que captura cualquier
  ruta bajo `/api`. El `HandlerExceptionResolver` solo da formato a lo que Spring MVC
  ya clasifica, y además cubre el tipo de contenido no admitido (415).
- **`If-Match` / `ETag` para el bloqueo optimista:** es lo más idiomático en HTTP,
  pero obliga a la SPA a gestionar cabeceras. La versión viaja en el cuerpo del PUT
  y en la respuesta, que es más simple para el cliente.
- **Borrado físico de artículos:** el estado ARCHIVADO ya existe y es reversible;
  un borrado no se puede deshacer ni auditar.

## Consecuencias

- La SPA de S3 tiene que pedir el token a `/api/v1/auth/csrf` y enviarlo en la
  cabecera que indica la respuesta; el login y el logout son POST de formulario.
- El contrato de la API se puede romper sin que se note: el CI publica el JSON,
  pero no hay comprobación de compatibilidad entre versiones. Con una sola versión
  (`v1`) no hace falta.
- El `REVOKE` de V6 solo se aplica donde existe el rol `rbc_app`; en los tests la
  base es efímera y la inmutabilidad se verifica a mano tras desplegar.
- Las páginas `/admin/login` y `/admin` son provisionales: S3 las sustituye por la
  SPA, y el endpoint de login y de logout no cambian.
