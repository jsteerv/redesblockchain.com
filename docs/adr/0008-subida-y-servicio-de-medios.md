# ADR 0008 — Subida y servicio de medios

**Estado:** aceptada · **Fecha:** 2026-12-06 · **Sesión:** S3

## Contexto

S2 dejó los medios en solo lectura: `media_asset` existía y el compose ya montaba un
volumen en `MEDIA_DIR`, pero no había forma de subir nada. La SPA de S3 tiene que poder
subir imágenes e insertarlas en un artículo, y el sitio público las muestra sin sesión.

## Decisión

### El formato se deduce del contenido, no de lo que declara el cliente

Solo se admiten PNG, JPEG y WebP, y se comprueban los primeros bytes del archivo. El
`Content-Type` de la subida lo pone el cliente y no es una garantía de nada. SVG no se
admite: es XML y puede llevar script.

### El nombre con el que se guarda lo genera el servidor

La clave es un UUID con la extensión del formato detectado. El nombre original se guarda
solo como metadato y sin carpetas. Así un nombre con `..` o con rutas no llega nunca al
sistema de archivos.

### El almacenamiento es un puerto con un adaptador de disco

`AlmacenArchivos` es la interfaz del dominio; `AlmacenEnDisco` escribe en el directorio
del volumen. El archivo se escribe antes de confirmar su registro en la base de datos: si
la transacción falla queda un archivo sin registrar, que no se sirve; nunca al revés.

### El límite de 5 MB se comprueba dos veces

Lo aplica el contenedor al recibir la subida y también el caso de uso. Los dos caminos
devuelven 413 con el mismo código, para que el límite no dependa de quién lo detecte.

### Las imágenes se sirven desde la aplicación, sin sesión

`GET /img/{clave}` es público porque el sitio las muestra a cualquiera. Solo se sirve lo
que está registrado en `media_asset`; el nombre solo puede ser una clave con la forma de
las que genera el servidor, la respuesta lleva `X-Content-Type-Options: nosniff` y una
caché de un año, porque una clave no cambia nunca.

No se guardan el ancho y el alto de la imagen: no hay librería de imagen en el proyecto y
el editor no los necesita.

## Alternativas descartadas

- **Confiar en el `Content-Type` de la subida:** el cliente lo controla; un HTML con
  script declarado como `image/png` pasaría el filtro.
- **Servir el directorio como recursos estáticos:** serviría cualquier archivo del
  volumen sin comprobar que está registrado.
- **Guardar las imágenes en la base de datos:** las copias de seguridad crecerían con
  binarios y la base del proyecto es pequeña.
- **Almacenamiento externo (S3):** añade un servicio y credenciales que el MVP no
  necesita.

## Consecuencias

- El volumen `media` es el único sitio donde están las imágenes: la copia de seguridad de
  la base de datos no las incluye y hay que respaldar el volumen aparte (se define en S5).
- Un archivo escrito cuyo registro falle queda huérfano en el volumen. No se sirve y se
  puede borrar.
- La URL de una imagen es pública para quien la conoce. La clave no se puede adivinar,
  pero no es un control de acceso: no se usa para nada privado.
