# ADR 0013 — Copias de seguridad, restauración y rollback

**Estado:** aceptada · **Fecha:** 2026-12-07 · **Sesión:** S5

## Contexto

El criterio de salida de M3 pide una copia de seguridad automática, una restauración
probada y un rollback probado (volver a la imagen anterior por SHA). Hasta S4 las copias
eran manuales: un `pg_dump` al directorio personal antes de cada despliegue. Además, las
imágenes que se suben al panel viven en un volumen de Docker y no están en la base de
datos (ADR 0008), así que `pg_dump` no las cubre.

## Decisión

### Qué se copia y dónde

`tools/backup.sh` hace una copia de la base de datos del proyecto en formato `custom` y
otra del volumen de medios, en `~/rbc-backups`, con permisos 700 para el directorio y 600
para los archivos (contienen correos y hashes de contraseña). Se conservan las últimas 14
copias de cada tipo.

La base se copia por el socket local de PostgreSQL con el usuario del host, que entra por
autenticación `peer`: no hace falta contraseña, ni un rol nuevo, ni leer el archivo de
entorno. Los medios se copian del contenedor con `docker compose cp`.

La copia guarda los propietarios y los permisos. Sin ellos, una restauración real dejaría
la base sin los `GRANT` que necesita la aplicación.

### Se programa con cron, en el host

Una línea en el crontab del usuario, a las 03:00. Es lo que ya existe en el servidor y no
añade ni un contenedor ni un servicio. La primera copia se hace a mano, para que el
directorio y el log existan antes de que corra cron.

### La restauración se prueba en un PostgreSQL efímero

`tools/verificar_restauracion.sh` restaura la última copia en un contenedor
`postgres:18-alpine` (perfil `restore`, con los datos en memoria) y compara los
recuentos con la base del host: migraciones, tablas, artículos, usuarios, mensajes,
suscriptores, rastros de auditoría y visitas. También compara el listado de archivos de
la copia de medios con el del volumen. No toca la base real y borra sus contenedores al
terminar.

El cliente tiene que ser de la versión del servidor o superior: `pg_restore` 16 no lee
un dump hecho por `pg_dump` 18. Por eso el perfil usa `postgres:18-alpine` y no la
imagen 16 que ya había en el host.

### El rollback es por imagen, con un override temporal

`tools/rollback.sh <sha>` escribe `.rollback.yml` (ignorado por git) con la imagen del
commit indicado y `pull_policy: if_not_present`, y levanta el contenedor con las dos `-f`
de siempre más ese override. No se toca `docker-compose.vps.yml`.

El override añade `SPRING_FLYWAY_IGNORE_MISSING_MIGRATIONS=true`. Al volver a una imagen
anterior, la base puede tener migraciones que esa imagen no conoce, y Flyway no arranca
si las ve aplicadas y no las encuentra. Las migraciones de S5 solo añaden columnas, así
que el esquema es compatible con la imagen de S4.

## Alternativas descartadas

- **`pg_dumpall`:** copia también los roles y la configuración del servidor, que no son
  del proyecto.
- **Formato SQL plano:** no se puede verificar con `pg_restore --list` ni restaurar por
  partes.
- **Copias dentro de la carpeta del proyecto:** el repositorio es público y la carpeta se
  sincroniza con git.
- **Un contenedor de respaldo encendido las 24 h:** cron ya está en el servidor y hace lo
  mismo con menos piezas.
- **Cambiar el volumen de medios por un directorio del host:** requeriría migrar los
  archivos y cambiar una decisión de despliegue que funciona.

## Consecuencias

- Las copias viven en el disco del propio servidor: no sobreviven a una pérdida del VPS.
  Si el sitio crece, hay que sacarlas a otro destino.
- La copia de medios necesita el contenedor `rbc-app` en marcha; si está parado, el
  script avisa y conserva la copia de la base.
- La retención es de 14 días: una corrupción silenciosa que tarde más en detectarse no
  tiene vuelta atrás.
- El rollback devuelve la aplicación, no la base de datos. Si el problema está en los
  datos, hay que restaurar la copia anterior.
