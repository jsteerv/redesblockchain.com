# ADR 0011 — Métricas propias, contacto y newsletter

**Estado:** aceptada · **Fecha:** 2026-12-07 · **Sesión:** S5

## Contexto

M3 pide tres cosas que el sitio todavía no tiene: un contador de visitas por artículo y
día, un formulario de contacto y un alta de newsletter, los dos últimos guardados en la
base de datos y sin correo saliente (decisión D7 del PRD). Las tablas `page_view`,
`contact_message` y `subscriber` existen desde V1, pero no había código detrás.

Las tres guardan datos de visitantes. Un contador de visitas no debe necesitar banner de
consentimiento, y un mensaje de contacto o un correo de newsletter son datos personales:
no pueden aparecer en los logs ni en el registro de auditoría, que es inmutable.

## Decisión

### Las visitas se suman con un `INSERT ... ON CONFLICT`, no con JPA

Cada visita a un artículo publicado es una fila por artículo y día (en UTC) con un
contador. El incremento es una sola sentencia nativa: dos visitas simultáneas se suman
las dos. Con JPA habría que leer, sumar y escribir, y una visita podría pisar a la otra.

Solo se guarda el número: no hay IP, ni cookie, ni identificador de sesión. Por eso las
métricas no necesitan consentimiento.

No se cuenta la visita de quien tiene sesión abierta en el panel, ni la de un rastreador
(reconocido por el agente de usuario, con una heurística), ni la de una IP que supera el
límite de 20 visitas por minuto al mismo artículo. Si la base de datos falla al
contar, la visita se pierde y la página se sirve igual: contar no puede tumbar un
artículo.

### Los formularios son HTML, se validan en el servidor y redirigen

Contacto y newsletter se envían con un formulario normal: token CSRF, validación con
Jakarta Validation, campo trampa (invisible y fuera del orden de tabulación) y límite
de tasa por IP (3 mensajes y 5 altas cada 10 minutos). Tras un envío correcto se
redirige a la misma página, así que recargar no vuelve a enviar el formulario. Un
envío automatizado recibe la misma respuesta que uno legítimo y no se guarda.

El contacto se modera desde el panel: marcar como leído y archivar. No se borra.

### El alta de newsletter es idempotente

El correo es único y el alta es un `INSERT ... ON CONFLICT DO NOTHING`: suscribirse
dos veces con el mismo correo no crea un segundo registro ni falla contra la restricción
de unicidad, tampoco si las dos peticiones llegan a la vez. Sin correo saliente no hay
confirmación pendiente: el alta queda `ACTIVO` y la baja se marca desde el panel.

### Los datos personales no salen de su tabla

La auditoría de «marcar como leído», «archivar» y «dar de baja» registra el cambio de
estado, no el contenido ni el correo. El registro de auditoría no se puede borrar, y
copiar ahí un mensaje de un visitante lo haría imborrable.

Los mensajes y los suscriptores son solo del ADMIN; las visitas, que son un agregado, las
ven ADMIN y EDITOR.

### El límite de tasa es una ventana deslizante en memoria

`LimitadorDeVentana` (en `shared/web`) es genérico: cada caso de uso crea el suyo con su
límite y su ventana. Es en memoria porque hay un solo contenedor y así una ráfaga de
peticiones no escribe una fila por cada una. Se pierde al reiniciar, y no se comparte
entre instancias: es un límite de seguridad, no de exactitud.

### La migración V13 solo añade

Dos columnas en `contact_message`, el valor por defecto de `subscriber.status` y un
índice parcial para la bandeja. Nada se quita ni se renombra: la imagen de S4 sigue
arrancando con este esquema, que es lo que hace posible el rollback por imagen.

## Alternativas descartadas

- **Analítica de terceros:** el PRD la excluye, y envía datos de los visitantes a
  servicios ajenos.
- **Una fila por visita:** la tabla crece sin límite para lo que se va a consultar (un
  total por día y un ranking de artículos).
- **Guardar la IP para no contar dos veces la misma visita:** convierte una métrica
  agregada en un dato personal.
- **Enviar correo de confirmación o de aviso:** el proyecto no envía correo (D7) y no
  instala nada nuevo en el servidor.
- **Borrar los mensajes de contacto:** el panel los archiva; el borrado no está en el
  alcance y la trazabilidad vale más que el ruido.

## Consecuencias

- El contador es una estimación: no distingue visitantes únicos y la heurística de
  rastreadores no los detecta todos. Sirve para saber qué se lee, no para medir
  campañas.
- El límite de tasa depende de que la IP que llega a la aplicación sea la real. Detrás
  de Cloudflare hay que configurarlo en el proxy; si no, se aplica por nodo de Cloudflare.
- `subscriber.status` ya no usa el valor `PENDING` que traía V1: no llegó a usarse.
- Los mensajes y los correos se conservan mientras no se archiven o se den de baja:
  hay que decidir su retención cuando el sitio tenga tráfico real.
