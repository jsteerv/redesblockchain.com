# ADR 0004 — Ajustes de despliegue tras el preflight

**Estado:** aceptada · **Fecha:** 2026-12-05

## Contexto

El preflight de S0 (`docs/PREFLIGHT.md`) dejó tres hechos que cambian lo que el
esqueleto traía por defecto:

1. El puerto `127.0.0.1:8080` del host está ocupado por otro servicio.
2. El firewall del host solo permite llegar a su PostgreSQL (5432) desde la red
   `bridge` por defecto de Docker (`172.17.0.0/16`), y PostgreSQL solo escucha en
   los gateways de las redes Docker que ya existen. Una red bridge nueva del
   proyecto recibiría otra subred y se quedaría sin ruta.
3. Hay un Redis en el host que la KB describe como broker de mensajes.

## Decisión

### Puerto 8090

La aplicación se publica en `127.0.0.1:8090`; el contenedor sigue escuchando en
8080. El fragmento de `infra/Caddyfile` apunta a ese puerto. Se eligió el 8090
por estar libre en el rango 8080–8100.

### Red `bridge` en el VPS

En el VPS, `docker-compose.vps.yml` hace que el contenedor `app` use la red
`bridge` por defecto de Docker en lugar de crear una red propia. Así llega al
PostgreSQL del host sin tocar el firewall ni la configuración de PostgreSQL.
El compose base conserva su red `rbc` para desarrollo local, donde `app` y `db`
se resuelven por nombre.

El enganche se hace con `network_mode: bridge` y no con `networks:`. Compose
añade un alias con el nombre del servicio en las redes que declara, y la red
`bridge` no admite alias: el primer arranque falló con «network-scoped aliases
are only supported for user-defined networks».

### Sin broker

Se mantiene el patrón **outbox transaccional sobre PostgreSQL**. El Redis del
host no se usa.

## Alternativas consideradas

- **Red propia y una regla de firewall para su subred:** aísla más el contenedor,
  pero modifica el firewall de un servidor que ya está en producción, y la regla
  tendría que aplicarla el propietario. El proyecto es efímero: no compensa.
- **Red del host (`network_mode: host`):** también funcionaría sin tocar nada,
  pero el contenedor vería todos los servicios de loopback del host. Peor
  aislamiento.
- **Usar Redis como broker:** añadiría una dependencia de un servicio compartido
  con otros y sin autenticación, y el MVP no tiene ningún consumidor asíncrono
  real: no hay correo saliente ni integraciones externas. El dispatcher
  programado sobre `outbox_event` basta.

## Consecuencias

- El despliegue no cambia nada del host: ni firewall, ni PostgreSQL, ni Caddy.
- El contenedor comparte segmento con los demás contenedores que usan la red
  `bridge`. Un aislamiento más fuerte exigiría tocar el firewall.
- `host.docker.internal` es el nombre con el que la app alcanza el PostgreSQL
  del host.
- La decisión sobre Redis se puede revisar si el MVP necesita colas o sesiones
  compartidas.
