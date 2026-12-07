# ADR 0016 — Contenido propio y glosario ampliado

**Estado:** aceptada · **Fecha:** 2026-12-07 · **Sesión:** S6

## Contexto

El sitio se publicó con los cuatro artículos de ejemplo que generó `tools/seed_content.py`
en S1 (V3). El PRD lo tenía como riesgo: «el sitio queda sin contenido real», con la
mitigación de convertirlos en contenido propio en M4. El glosario tenía ocho términos,
los justos para que la página no estuviera vacía.

## Decisión

### Los seeds se archivan, no se borran

`V16__contenido_propio.sql` archiva los cuatro artículos de ejemplo y publica seis
artículos propios. Se archivan porque es la regla del proyecto para el contenido: lo
que se retira del sitio público sigue en el panel y conserva su historial y sus visitas.

### Seis artículos, sin cifras volátiles

| Artículo | Categoría |
|---|---|
| Bloques, hashes y cadena: por qué alterar el pasado sale tan caro | Fundamentos |
| Consenso: cómo se ponen de acuerdo los nodos sin un jefe | Protocolos |
| Capas 2 y rollups: cómo se descongestiona la red principal | Infraestructura |
| Llaves, semillas y billeteras: quién custodia de verdad tus activos | Seguridad |
| Stablecoins: el dinero estable que circula por la red | Protocolos |
| MiCA: qué cambia en Europa para quien opera con criptoactivos | Regulación |

Son textos divulgativos. Evitan precios, cotizaciones y cifras que cambien con el
tiempo: explican mecanismos, que es lo que un sitio de contenido sobre redes puede
sostener sin reescribirse cada mes. Los redacta el agente y los aprueba el propietario
antes de publicarlos.

Cada artículo se inserta con su revisión inicial en `article_revision`, igual que hace
el panel al crear uno: el historial no distingue entre lo creado desde la aplicación y
lo creado por una migración.

### Glosario de ocho a cuarenta términos

`V17__glosario_ampliado.sql` añade 32 términos sobre redes, consenso, claves, capas 2 y
regulación. La vista los agrupa por inicial (`GlosarioVista`) y la página muestra un
índice de letras: con ocho términos no hacía falta, con cuarenta sí.

## Alternativas consideradas

- **Borrar los seeds:** más limpio en el panel, pero rompe la regla de archivar y
  arrastra las visitas y las revisiones que tienen asociadas.
- **Mantener los seeds y añadir dos artículos:** menos trabajo, pero el sitio seguiría
  mostrando contenido que se escribió como ejemplo.
- **Dejar el sitio vacío para que el propietario escriba desde el panel:** el panel
  funciona, pero un sitio sin contenido no demuestra nada.

## Consecuencias

- Los tests que se apoyaban en los seeds (`SitioPublicoTest`, `BusquedaIntegrationTest`,
  `VisitasTest`) ahora se apoyan en el contenido propio, y hay uno que comprueba que los
  artículos de ejemplo ya no se ven.
- El sitemap y la búsqueda cambian con la migración: es el momento de volver a pedir
  la indexación en los buscadores.
- `tools/seed_content.py` sigue en el repositorio: genera la V3, que ya está aplicada y
  no se puede regenerar.
