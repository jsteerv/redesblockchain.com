-- ============================================================
-- V16 — Contenido propio del sitio
--
-- Sustituye los cuatro articulos de ejemplo de V3 por seis articulos propios.
-- Los seeds no se borran: se archivan, igual que haria el panel. Dejan de verse
-- en el sitio publico y siguen en el listado del panel como archivados.
--
-- Todo se inserta con ON CONFLICT DO NOTHING: aplicarla dos veces no cambia nada.
-- ============================================================

-- El archivado va primero: si esta migracion se aplica en una base donde los seeds
-- ya estan archivados, no hay nada que hacer.
UPDATE article SET status = 'ARCHIVADO', updated_at = now()
WHERE status = 'PUBLICADO'
  AND slug IN ('aave-como-un-protocolo-de-lending-mueve-capital-entre-depositos-y-prestamos',
               'nodos-y-rpc-la-infraestructura-que-sostiene-una-aplicacion-blockchain',
               'auditoria-de-contratos-que-revisar-antes-de-desplegar',
               'legislacion-y-protocolos-que-esperar');

-- Categorias y etiquetas
INSERT INTO category (name, slug) VALUES ('Fundamentos', 'fundamentos') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Bitcoin', 'bitcoin') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Bloque', 'bloque') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Hash', 'hash') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Criptografía', 'criptografia') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Consenso', 'consenso') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Prueba de trabajo', 'prueba-de-trabajo') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Prueba de participación', 'prueba-de-participacion') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Capa 2', 'capa-2') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Rollup', 'rollup') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Escalabilidad', 'escalabilidad') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Billetera', 'billetera') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Claves', 'claves') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Semilla', 'semilla') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Autocustodia', 'autocustodia') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Stablecoin', 'stablecoin') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Pagos', 'pagos') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('MiCA', 'mica') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Regulación UE', 'regulacion-ue') ON CONFLICT (slug) DO NOTHING;
INSERT INTO tag (name, slug) VALUES ('Exchanges', 'exchanges') ON CONFLICT (slug) DO NOTHING;

-- Articulos
INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Bloques, hashes y cadena: por qué alterar el pasado sale tan caro', 'bloques-hashes-y-cadena-por-que-alterar-el-pasado-sale-tan-caro',
        'Qué hay dentro de un bloque, qué es un hash y cómo la unión de ambos hace que modificar una transacción antigua obligue a rehacer todo lo que vino después.',
        $cuerpo$# Un bloque es un lote de transacciones con cabecera

Un bloque reúne un grupo de transacciones y les pone delante una cabecera con los datos que lo identifican: el hash del bloque anterior, un resumen de las transacciones que contiene y un número que se ajusta para que el bloque sea difícil de producir.

## El hash: un resumen que no se puede deshacer

Un hash es el resultado de una función que convierte cualquier dato en una cadena de longitud fija. Dos propiedades lo hacen útil:

- **Es determinista.** Los mismos datos dan siempre el mismo hash.
- **Es sensible.** Cambiar un solo carácter del contenido cambia el hash por completo.

No se puede invertir un hash para recuperar el dato, pero sí se puede comprobar: si el hash de un bloque coincide con el que anuncia, el contenido es el que era.

## La cadena

Cada bloque guarda el hash del anterior. Así quedan enlazados: cambiar una transacción del bloque 100 cambia su hash, y con él el del 101, el del 102 y todos los siguientes.

## Por qué la cadena no basta

El enlace por hash detecta cualquier cambio, pero no lo impide. Un atacante que controle suficientes nodos podría reescribir la historia y recalcular todos los hashes. Lo que lo hace caro no es el hash: es el consenso. En Bitcoin, producir un bloque válido exige gastar energía en un cálculo; reescribir diez bloques exige repetir ese trabajo diez veces y, además, alcanzar a la red. Por eso se dice que la cadena es inmutable en la práctica, no por definición.

## Qué significa esto para quien usa la red

- **Lo escrito queda escrito.** Un registro que llega a un bloque confirmado no se borra ni se edita: se corrige con otra transacción.
- **No hay confianza ciega.** Cada nodo comprueba por su cuenta que los bloques que recibe cumplen las reglas.
- **La privacidad no sale gratis.** La cadena es pública: lo que se guarda en ella lo puede leer cualquiera, y para siempre.
$cuerpo$,
        'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'fundamentos'),
        '2026-11-19 09:00:00+00', '2026-11-19 09:00:00+00', '2026-11-19 09:00:00+00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'bloques-hashes-y-cadena-por-que-alterar-el-pasado-sale-tan-caro' AND t.slug IN ('bloque', 'hash', 'criptografia', 'bitcoin')
ON CONFLICT DO NOTHING;

INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Consenso: cómo se ponen de acuerdo los nodos sin un jefe', 'consenso-como-se-ponen-de-acuerdo-los-nodos-sin-un-jefe',
        'El problema del doble gasto, la prueba de trabajo de Bitcoin y la prueba de participación de Ethereum: qué garantiza cada una y qué le cuesta a la red.',
        $cuerpo$# El problema

Una red de nodos que no se conocen entre sí tiene que ponerse de acuerdo sobre qué transacciones han ocurrido y en qué orden. Sin ese acuerdo, la misma moneda se puede gastar dos veces. A esto se suma que los mensajes llegan tarde, que algunos nodos fallan y que otros pueden mentir: es el problema de los generales bizantinos, y el consenso es la forma de resolverlo.

## Prueba de trabajo

En Bitcoin, los nodos compiten por resolver un acertijo: encontrar un número que, junto con la cabecera del bloque, dé un hash con ciertas propiedades. No hay atajo: la única forma de ganar es probar valores hasta acertar.

- **Cuesta energía.** Ese gasto es lo que da valor a la cadena: reescribirla exige repetir el trabajo.
- **Se autorregula.** La dificultad se ajusta para que salga un bloque aproximadamente cada diez minutos, haya más o menos nodos compitiendo.
- **La cadena válida es la que acumula más trabajo.** Un atacante necesitaría más potencia que el resto de la red junta para sostener una versión alternativa.

## Prueba de participación

En Ethereum, los validadores bloquean capital (32 ETH por validador) como garantía. El protocolo elige de forma pseudoaleatoria a quien propone el siguiente bloque, y el resto vota si está de acuerdo.

- **El capital sustituye a la energía.** Falsear votos o firmar dos bloques a la vez se castiga con la pérdida de parte del depósito.
- **La cadena válida es la que acumula más votos.** Los bloques se vuelven definitivos cuando dos tercios de los validadores los han confirmado.
- **Hay un coste de entrada.** Participar exige capital y disponibilidad permanente; quien no puede permitirse un validador propio puede delegar en un servicio.

## Lo que tienen en común

Las dos cambian una cosa por otra: la prueba de trabajo gasta energía y la prueba de participación compromete capital. En ambas, la seguridad depende de lo caro que le salga a un atacante controlar la red. Y en ambas el usuario corriente participa de forma indirecta: ejecutando un nodo, delegando o simplemente eligiendo a quién confiar.
$cuerpo$,
        'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'protocolos'),
        '2026-11-23 09:00:00+00', '2026-11-23 09:00:00+00', '2026-11-23 09:00:00+00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'consenso-como-se-ponen-de-acuerdo-los-nodos-sin-un-jefe' AND t.slug IN ('consenso', 'prueba-de-trabajo', 'prueba-de-participacion', 'bitcoin', 'ethereum')
ON CONFLICT DO NOTHING;

INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Capas 2 y rollups: cómo se descongestiona la red principal', 'capas-2-y-rollups-como-se-descongestiona-la-red-principal',
        'Qué es un rollup, en qué se diferencian los optimistas de los de conocimiento cero y qué riesgos asume quien usa una capa 2.',
        $cuerpo$# El cuello de botella

La red principal de Ethereum prioriza la seguridad sobre la velocidad: cada transacción se ejecuta y se verifica en todos los nodos. Cuando la demanda sube, el espacio en los bloques escasea y las comisiones suben. Una capa 2 es una red que se apoya en la principal para descargar ese trabajo sin perder su garantía.

## Qué hace un rollup

Un rollup ejecuta las transacciones en su propia cadena y publica en la red principal dos cosas: un resumen del estado resultante y los datos de las transacciones. Con esos datos, cualquiera puede reconstruir la historia y comprobar que el resultado es correcto.

La diferencia está en cómo se comprueba:

- **Optimista.** Se asume que el resultado es correcto y se abre un plazo para impugnarlo. Es más sencillo de construir, pero retirar fondos a la red principal tarda días.
- **De conocimiento cero.** Se publica una prueba criptográfica de que el resultado es válido. Las retiradas son rápidas, pero generar la prueba es costoso.

## Qué cambia para quien lo usa

- **Las comisiones bajan y las transacciones son más rápidas**, porque ya no compiten por el espacio de la red principal.
- **La seguridad se hereda, con condiciones.** Un rollup es tan seguro como el mecanismo que permite demostrar que un resultado es falso, y como la publicación de los datos.
- **El secuenciador importa.** Es quien ordena las transacciones antes de publicarlas; hoy suele ser un operador centralizado, y de él depende que la red no censure.
- **Los puentes son el punto débil.** Mover fondos entre la capa 1 y la 2 implica contratos que han sido objetivo de ataques.

## Cuándo tiene sentido

Para pagos pequeños, juegos o aplicaciones con muchas interacciones, una capa 2 es la opción natural. Para guardar valor a largo plazo o para cantidades grandes, la red principal sigue siendo la referencia.
$cuerpo$,
        'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'infraestructura'),
        '2026-11-27 09:00:00+00', '2026-11-27 09:00:00+00', '2026-11-27 09:00:00+00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'capas-2-y-rollups-como-se-descongestiona-la-red-principal' AND t.slug IN ('capa-2', 'rollup', 'ethereum', 'escalabilidad')
ON CONFLICT DO NOTHING;

INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Llaves, semillas y billeteras: quién custodia de verdad tus activos', 'llaves-semillas-y-billeteras-quien-custodia-de-verdad-tus-activos',
        'Qué es una clave privada, qué es la frase semilla y qué diferencia hay entre una billetera sin custodia y un exchange: la diferencia entre ser dueño y ser acreedor.',
        $cuerpo$# En la red no hay cuentas, hay llaves

En una blockchain no existe una cuenta con contraseña que alguien pueda restablecer. Lo que existe es un par de claves: una clave privada, que sirve para firmar, y una clave pública, de la que se deriva la dirección que todos ven. Firmar con la clave privada es lo que autoriza mover los activos; quien tiene esa clave, tiene los activos.

## La frase semilla

Guardar una clave privada por cada dirección sería inmanejable. Por eso las billeteras usan una frase semilla: 12 o 24 palabras que generan todas las claves. Esa frase es la copia de seguridad completa.

- **Es el único respaldo.** Si se pierde y el dispositivo falla, los activos quedan inaccesibles.
- **No se puede cambiar.** No hay «recuperar contraseña»: quien la lea puede vaciar la billetera.
- **Conviene probar la recuperación** en un dispositivo nuevo antes de depositar cantidades importantes.

## Dos formas de guardar

- **Sin custodia.** La billetera guarda las claves en el dispositivo del usuario, sea una aplicación o una billetera de hardware. El usuario es dueño de sus activos y responsable de su seguridad.
- **Con custodia.** Un exchange o un servicio guarda las claves por el usuario. Es más cómodo y permite recuperar el acceso, pero el usuario tiene un saldo en la plataforma, no activos en la cadena: si el servicio quiebra o bloquea la cuenta, el problema es suyo.

## Reglas que evitan la mayoría de las pérdidas

- No escribir la semilla en ningún sitio en línea ni en una foto del móvil.
- Usar una billetera de hardware para cantidades que dolería perder.
- Verificar la dirección a la que se envía: un solo carácter distinto es otra billetera.
- Revisar qué permisos se dan a los contratos: una aprobación ilimitada permite gastar el saldo más adelante.
- Desconfiar de los mensajes urgentes: el soporte de ningún protocolo pide la semilla.
$cuerpo$,
        'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'seguridad'),
        '2026-12-01 09:00:00+00', '2026-12-01 09:00:00+00', '2026-12-01 09:00:00+00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'llaves-semillas-y-billeteras-quien-custodia-de-verdad-tus-activos' AND t.slug IN ('billetera', 'claves', 'semilla', 'autocustodia')
ON CONFLICT DO NOTHING;

INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('Stablecoins: el dinero estable que circula por la red', 'stablecoins-el-dinero-estable-que-circula-por-la-red',
        'Qué es una stablecoin, cómo se mantiene la paridad con el dólar y qué riesgo asume quien la usa en cada uno de los tres modelos: reserva, colateral y algoritmo.',
        $cuerpo$# Qué es

Una stablecoin es un token que busca valer lo mismo que una moneda de curso legal, casi siempre el dólar. Su función es sencilla: dar estabilidad a un sistema que, por lo demás, es muy volátil. Con una stablecoin se puede pagar, ahorrar o negociar dentro de la red sin volver al sistema bancario.

## Cómo se mantiene la paridad

El precio se mantiene porque siempre hay una forma de crear o destruir tokens a cambio de su valor:

- **Con reserva.** El emisor guarda efectivo y valores a corto plazo por el mismo importe que ha emitido, y se compromete a canjear un token por un dólar. USDC y USDT funcionan así. El riesgo es la contraparte: que la reserva no exista, no sea suficiente o se congele.
- **Con colateral en criptoactivos.** El usuario bloquea un colateral que vale más que la stablecoin que recibe; si el colateral baja, la posición se liquida. DAI, de MakerDAO, es el caso más conocido. El riesgo es el propio colateral y la velocidad de la liquidación.
- **Algorítmicas.** No hay reserva ni colateral: la paridad se sostiene con reglas que amplían o reducen la oferta. En mayo de 2022, UST, del ecosistema Terra, perdió la paridad y el mecanismo no pudo recuperarla. El riesgo es de diseño.

## Qué se gana y qué se arriesga

- **Se gana** liquidación las 24 horas, siete días a la semana, y programabilidad: un contrato puede pagar de forma automática.
- **Se arriesga** una desvinculación temporal o permanente, y que el emisor pueda congelar una dirección si lo exige la ley o su política.
- **No es un depósito bancario.** No tiene garantía de depósitos: el riesgo lo asume quien la guarda.

## Dónde se usan

Las stablecoins son la moneda de cambio de las finanzas descentralizadas: sin ellas, cada operación tendría que convertirse a un activo volátil. También se usan para pagos internacionales y como refugio temporal cuando el mercado cae.
$cuerpo$,
        'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'protocolos'),
        '2026-12-04 09:00:00+00', '2026-12-04 09:00:00+00', '2026-12-04 09:00:00+00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'stablecoins-el-dinero-estable-que-circula-por-la-red' AND t.slug IN ('stablecoin', 'defi', 'pagos')
ON CONFLICT DO NOTHING;

INSERT INTO article (title, slug, summary, content_md, status, category_id, published_at, created_at, updated_at)
VALUES ('MiCA: qué cambia en Europa para quien opera con criptoactivos', 'mica-que-cambia-en-europa-para-quien-opera-con-criptoactivos',
        'El reglamento europeo de mercados de criptoactivos: a quién obliga, cómo clasifica los tokens y qué debe mirar un usuario antes de elegir plataforma.',
        $cuerpo$# Qué es MiCA

MiCA es el Reglamento (UE) 2023/1114, la primera norma europea que regula los criptoactivos de forma específica. Se aplica en toda la Unión Europea desde el 30 de diciembre de 2024 y sustituye a los mosaicos de normas nacionales que existían antes.

## A quién obliga

- **A los proveedores de servicios** (exchanges, custodios, plataformas de negociación y asesoramiento): necesitan una autorización única que les permite operar en toda la UE, y cumplen requisitos de capital, segregación de los activos de los clientes, información y gestión de conflictos de interés.
- **A los emisores de stablecoins**: deben mantener reservas, garantizar el derecho de reembolso y no pagar intereses por los tokens.
- **A quien ofrece servicios desde fuera de la UE** a residentes europeos: también entra en el alcance.

## Cómo clasifica los tokens

MiCA distingue los tokens de pago, los tokens referenciados a activos y el resto de criptoactivos. Los tokens fungibles, como las stablecoins, entran en la norma; los tokens únicos y no fungibles, como la mayoría de los NFT, quedan fuera, salvo que se comporten como medios de pago.

## Lo que no hace

MiCA regula a las personas y entidades que emiten o prestan servicios. Un protocolo que funciona sin emisor ni intermediario identificable no tiene, en principio, un responsable claro al que exigirle nada, y por eso queda fuera de la mayor parte de la norma.

## Qué debe mirar un usuario

- Que el proveedor esté autorizado: los registros públicos de los supervisores permiten comprobarlo.
- Que informe de los riesgos y de las comisiones antes de contratar.
- Que separe los activos de los clientes de los propios, para que una quiebra no se los lleve.
- Que explique cómo se custodian los activos y qué ocurre si la plataforma cierra.

Este artículo es una introducción divulgativa, no asesoramiento legal.
$cuerpo$,
        'PUBLICADO',
        (SELECT id FROM category WHERE slug = 'regulacion'),
        '2026-12-06 09:00:00+00', '2026-12-06 09:00:00+00', '2026-12-06 09:00:00+00')
ON CONFLICT (slug) DO NOTHING;
INSERT INTO article_tag (article_id, tag_id)
SELECT a.id, t.id FROM article a CROSS JOIN tag t
WHERE a.slug = 'mica-que-cambia-en-europa-para-quien-opera-con-criptoactivos' AND t.slug IN ('mica', 'regulacion-ue', 'stablecoin', 'exchanges')
ON CONFLICT DO NOTHING;

-- Historial: una revision por cada articulo creado, como hace el panel al crear uno.
INSERT INTO article_revision (article_id, title, content_md, created_at)
SELECT a.id, a.title, a.content_md, a.created_at
FROM article a
WHERE a.slug IN (
               'bloques-hashes-y-cadena-por-que-alterar-el-pasado-sale-tan-caro',
               'consenso-como-se-ponen-de-acuerdo-los-nodos-sin-un-jefe',
               'capas-2-y-rollups-como-se-descongestiona-la-red-principal',
               'llaves-semillas-y-billeteras-quien-custodia-de-verdad-tus-activos',
               'stablecoins-el-dinero-estable-que-circula-por-la-red',
               'mica-que-cambia-en-europa-para-quien-opera-con-criptoactivos'
)
  AND NOT EXISTS (SELECT 1 FROM article_revision r WHERE r.article_id = a.id);
