# Decisiones de arquitectura (ADR)

Cada ADR registra una decisión que se puede discutir: qué se eligió, qué se descartó y
por qué. Todas están **aceptadas**; ninguna queda abierta.

| ADR | Decisión | Sesión |
|---|---|---|
| [0001](0001-recordatorio-arquitectura.md) | Monolito modular: módulos por funcionalidad con cuatro capas | — |
| [0002](0002-un-solo-contenedor-de-aplicacion.md) | Un solo contenedor: la SPA se compila dentro del jar | — |
| [0003](0003-versiones-vigentes.md) | Versiones de Spring Boot, React y Vite | S0 |
| [0004](0004-ajustes-de-despliegue-tras-el-preflight.md) | Ajustes de despliegue según lo que había en el servidor | S0 |
| [0005](0005-identidad-y-api-del-panel.md) | Sesión con cookie, roles, API del panel y auditoría | S2 |
| [0006](0006-flujo-editorial-y-outbox.md) | Flujo editorial y outbox sobre PostgreSQL | S3 |
| [0007](0007-modelo-de-dominio-savings.md) | Dominio de depósitos, préstamos y colateral | S3 |
| [0008](0008-subida-y-servicio-de-medios.md) | Subida y servicio público de imágenes | S3 |
| [0009](0009-panel-spa.md) | Panel como SPA de React | S3 |
| [0010](0010-pnpm-en-el-frontend.md) | pnpm como gestor de paquetes del frontend | S3 |
| [0011](0011-metricas-contacto-y-newsletter.md) | Métricas propias, contacto y newsletter sin correo | S5 |
| [0012](0012-hardening.md) | Cabeceras, CSP, límites de tasa y Actuator | S5 |
| [0013](0013-copias-de-seguridad-y-rollback.md) | Copias de seguridad, restauración y rollback por imagen | S5 |
| [0014](0014-publicacion-en-www.md) | Publicación en `www` con el Caddy del host y Cloudflare | S5 |
| [0015](0015-identidad-visual.md) | Identidad visual «TRON + HUD ámbar» | S6 |
| [0016](0016-contenido-propio-y-glosario.md) | Contenido propio y glosario ampliado | S6 |

Para escribir uno nuevo: copiar el formato de cualquiera, numerarlo a continuación y
añadir la fila a esta tabla.
