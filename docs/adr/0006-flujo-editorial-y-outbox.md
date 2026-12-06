# ADR 0006 — Flujo editorial con revisiones y outbox transaccional

**Estado:** aceptada · **Fecha:** 2026-12-06 · **Sesión:** S3

## Contexto

S3 convierte el panel en el lugar donde se escribe el contenido. `Article` ya tenía los
tres estados (BORRADOR, PUBLICADO, ARCHIVADO), pero las transiciones no se validaban:
se podía publicar un artículo archivado o archivar un borrador, y el controlador
prometía que archivar era reversible sin que existiera la operación inversa. La tabla
`article_revision` estaba creada y era inmutable para el rol de la aplicación, pero
nadie escribía en ella.

El PRD pide además eventos de dominio sin instalar un broker en el servidor (B11). La
tabla `outbox_event` existía desde V1, sin código que la usara.

## Decisión

### El estado decide qué operación se puede hacer

El flujo es BORRADOR → PUBLICADO → ARCHIVADO, y `desarchivar` devuelve un artículo
archivado a BORRADOR. Cada operación exige el estado que le corresponde y lanza un
conflicto (409, `TRANSICION_INVALIDA`) en cualquier otro caso. Un artículo archivado
está congelado: no se edita hasta desarchivarlo, y así el archivo significa siempre lo
mismo. Al desarchivar se borra la fecha de publicación; al volver a publicar se fija
una nueva.

### Una revisión por cada escritura de contenido

Crear un artículo y cada edición guardan una copia de título y cuerpo en
`article_revision` con su autor y su fecha. El historial se consulta paginado, de la
más reciente a la más antigua. No se guardan diferencias (diff) ni se puede restaurar
una versión anterior: el MVP necesita saber qué se escribió y quién, no deshacer.

### El evento se guarda en la misma transacción que el cambio

Cada cambio de estado registra un evento (`articulo.publicado`, `articulo.archivado`,
`articulo.desarchivado`) con `OutboxService.registrar`, que exige una transacción
abierta igual que la auditoría. Si el cambio se revierte, el evento también.

### El outbox es un puerto del dominio con un adaptador JPA

`OutboxRepository` es una interfaz del dominio sin tipos de Spring; `JpaOutboxRepository`
la implementa con Spring Data. El dominio y los casos de uso no conocen la tabla.

### El dispatcher entrega en proceso, con bloqueo y con tope de intentos

- `OutboxDispatcher.despachar()` recorre los pendientes (lote de 50) y entrega cada uno
  en su propia transacción: el fallo de uno no detiene el lote.
- Al procesar, la fila se bloquea (`SELECT … FOR UPDATE`): dos despachadores no
  entregan el mismo evento a la vez.
- Cada fallo suma un intento en una transacción aparte. Al tercero el evento queda
  FALLIDO y deja de reintentarse, para que un fallo permanente no bloquee la cola.
- `DespachadorProgramado` lanza una pasada cada 5 segundos. Los tests lo apagan y
  llaman al dispatcher a mano, sin esperas.
- La entrega es «al menos una vez» y va a manejadores en proceso (`ManejadorEvento`).
  Hoy el único es el registro estructurado; añadir un consumidor es añadir un bean.

V8 añade a `outbox_event` las columnas `published_at` y `last_error` (sin ellas un
evento FALLIDO no se diagnostica) y una restricción `CHECK` sobre el estado.

## Alternativas descartadas

- **Redis como broker:** el host lo tiene, pero el proyecto decidió no usarlo; además
  un evento publicado en Redis se pierde si el contenedor se reinicia.
- **RabbitMQ o Kafka:** obligan a instalar algo nuevo en el servidor.
- **Eventos en memoria con `ApplicationEventPublisher`:** el consumidor puede reaccionar
  a un cambio que luego se revierte, y no queda rastro si el proceso muere.
- **Leer la tabla de eventos bajo demanda, sin dispatcher:** no es asíncrono; el
  consumidor tendría que acordarse de preguntar.

## Consecuencias

- Mensajería sin broker y sin perder eventos si el contenedor se reinicia.
- La entrega tarda hasta 5 segundos y es «al menos una vez»: un manejador con efectos
  externos tiene que ser idempotente.
- Un evento FALLIDO no se reintenta solo; en el MVP se mira en `GET /api/v1/outbox`
  (solo ADMIN) y no hay reenvío desde el panel.
- No hay consumidores externos: esto no sustituye a un broker si algún día hace falta.
