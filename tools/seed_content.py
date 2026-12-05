#!/usr/bin/env python3
"""Genera la migracion de contenido de ejemplo del sitio (V3__seed_ejemplo.sql).

Escribe SQL en stdout: categorias, etiquetas, articulos, glosario, la pagina
«Acerca de» provisional y la entrada S0 del DevLog. Todo con fechas fijas e
`ON CONFLICT DO NOTHING`, para que aplicarla dos veces no cambie nada.

Uso:
    python3 tools/seed_content.py > backend/src/main/resources/db/migration/V3__seed_ejemplo.sql

La migracion se genera una vez y se sube al repositorio. Una vez aplicada en
alguna base de datos, no se regenera: Flyway comprobaria que el archivo cambio.
"""
from __future__ import annotations

import json
import re
import sys
import unicodedata

FECHA_BASE = "2026-11-27 09:00:00+00"
DIAS_ENTRE_ARTICULOS = 3

CATEGORIAS = [
    ("Protocolos", "protocolos"),
    ("Regulación", "regulacion"),
    ("Infraestructura", "infraestructura"),
    ("Seguridad", "seguridad"),
]

ETIQUETAS = ["DeFi", "Lending", "Aave", "Ethereum", "Auditoría", "Nodos"]

ARTICULOS = [
    {
        "titulo": "Aave: cómo un protocolo de lending mueve capital entre depósitos y préstamos",
        "resumen": "Cómo funciona el lending en DeFi: depósitos, préstamos, tasa de interés, colateral y liquidación, explicados sobre Aave.",
        "categoria": "protocolos",
        "etiquetas": ["defi", "lending", "aave", "ethereum"],
        "cuerpo": """# Lending en DeFi

Un protocolo de lending como Aave recibe depósitos de quien busca rendimiento y los presta a quien acepta pagar interés. No hay intermediario: las reglas están en contratos desplegados en Ethereum y se ejecutan igual para todos.

## Cómo funciona

- **Depósito.** El usuario bloquea un activo en el contrato y recibe a cambio un saldo que rinde según la tasa del mercado.
- **Préstamo.** Otro usuario toma activos del fondo común dejando un colateral que suele valer más que la deuda.
- **Tasa de interés.** La fija la demanda: cuanto más se presta, más sube la tasa para quien pide y para quien deposita.
- **Liquidación.** Si el colateral baja y deja de cubrir la deuda, el protocolo permite a cualquiera liquidar la posición.

## Por qué importa

El riesgo no desaparece: se vuelve explícito y medible. La salud de una posición se expresa con un número (la relación entre deuda y colateral) y las reglas de liquidación son públicas.
""",
    },
    {
        "titulo": "Nodos y RPC: la infraestructura que sostiene una aplicación blockchain",
        "resumen": "Qué hay entre una aplicación y la cadena: nodos, proveedores de RPC y qué cambia al ejecutar tu propio nodo.",
        "categoria": "infraestructura",
        "etiquetas": ["nodos", "ethereum"],
        "cuerpo": """# Nodos y RPC

Una aplicación no habla con la cadena directamente. Lee el estado y envía transacciones a través de un nodo, normalmente usando JSON-RPC. Ese nodo puede ser propio o de un proveedor externo.

## Qué aporta cada opción

- **Proveedor externo.** Se empieza en minutos y no hay que mantener nada, pero se depende de su disponibilidad y de sus límites de uso.
- **Nodo propio.** Se valida la cadena de forma independiente, se protege la privacidad de las consultas y no hay límites de cuota; a cambio, hay que operar y actualizar el nodo.

## La decisión

Para un prototipo, un proveedor externo es suficiente. Cuando la aplicación crece o maneja datos sensibles, ejecutar un nodo propio deja de ser un lujo.
""",
    },
    {
        "titulo": "Auditoría de contratos: qué revisar antes de desplegar",
        "resumen": "Cuatro preguntas que conviene responder antes de desplegar un contrato: permisos, movimiento de fondos, errores y actualizaciones.",
        "categoria": "seguridad",
        "etiquetas": ["auditoria", "ethereum"],
        "cuerpo": """# Auditoría de contratos

Antes de desplegar un contrato conviene responder cuatro preguntas: quién puede llamar cada función, cómo se mueven los fondos, qué ocurre ante un error y quién puede actualizarlo.

## Lista de comprobación

- **Permisos mínimos.** Que solo las cuentas necesarias puedan ejecutar las operaciones críticas.
- **Eventos.** Emitir un evento en cada cambio de estado relevante: es la forma de reconstruir qué pasó.
- **Pausa.** Un mecanismo de parada para incidentes, con criterios claros de activación.
- **Actualizaciones.** Si el contrato es actualizable, documentar quién puede hacerlo y con qué controles.

Una auditoría no garantiza que no haya errores: reduce la probabilidad de que los más evidentes lleguen a producción.
""",
    },
    {
        "titulo": "Legislación y protocolos: qué esperar",
        "resumen": "La regulación financiera avanza más despacio que la tecnología; esa asimetría define el margen de operación de los protocolos.",
        "categoria": "regulacion",
        "etiquetas": ["defi"],
        "cuerpo": """# Legislación y protocolos

La regulación avanza más despacio que la tecnología, y esa asimetría define el margen de operación de un protocolo de finanzas hasta que aparece su primera norma específica.

## Qué suele preguntarse primero

- ¿Quién custodia los fondos: el usuario o una entidad intermediaria?
- ¿El activo es un medio de pago, un valor o una utilidad?
- ¿Qué información se exige para prevenir el blanqueo de capitales?

Las respuestas cambian por jurisdicción y por tipo de protocolo, así que el diseño técnico y el marco legal se influyen mutuamente.
""",
    },
]

GLOSARIO = [
    ("DeFi", "Finanzas descentralizadas: protocolos que operan sobre una cadena pública sin intermediario."),
    ("Contrato inteligente", "Código desplegado en una cadena que ejecuta lógica de forma determinista."),
    ("Depósito", "Activo bloqueado en un protocolo para generar rendimiento."),
    ("Préstamo", "Activo tomado contra colateral, con interés y liquidación."),
    ("Colateral", "Garantía que respalda un préstamo y que se liquida si la posición deja de ser solvente."),
    ("Liquidación", "Proceso por el que se ejecuta la garantía de una posición insolvente."),
    ("Nodo", "Programa que guarda una copia de la cadena y responde a las consultas de las aplicaciones."),
    ("RPC", "Remote Procedure Call: protocolo con el que una aplicación consulta el estado de la cadena y envía transacciones a un nodo."),
]

PAGINA_ACERCA_DE = {
    "titulo": "Acerca de",
    "slug": "acerca-de",
    "contenido": """> **Texto provisional.** Esta página se completará en una próxima sesión.

Aquí voy a contar quién soy, por qué construí este proyecto y cómo trabajo. Hasta entonces, el [DevLog](/devlog) recoge lo que he ido haciendo sesión a sesión.
""",
}

DEVLOG_S0 = {
    "sesion": "S0",
    "fecha": "2026-12-05",
    "titulo": "Dejar el esqueleto corriendo en el VPS",
    "resumen": (
        "La aplicación ya corre en el VPS con su propia base de datos, y el CI publica la imagen "
        "en cada cambio. El servidor ya tenía Caddy, PostgreSQL y Docker: el proyecto se adaptó "
        "a ellos en lugar de instalar nada."
    ),
    "pasos": [
        "Leí la base de conocimiento del servidor antes de proponer nada: evitó instalar cosas que ya estaban.",
        "Creé la base de datos y dos roles, uno para la aplicación y otro para las migraciones, en el PostgreSQL del host.",
        "Levanté la aplicación con Docker Compose y comprobé que el endpoint de salud respondiera `UP`.",
        "Dejé el CI en verde: 8 tests, incluidas las reglas de arquitectura y un test de integración sobre PostgreSQL real.",
        "El primer arranque falló porque la red `bridge` de Docker no admite los alias de Compose; lo resolví publicando la app solo en loopback.",
        "Elegí el puerto 8090 porque el 8080 ya lo ocupaba otro servicio.",
    ],
    "metricas": {"tests": 8},
}


def slug(texto: str) -> str:
    """Convierte un titulo en un slug: sin tildes, en minusculas y con guiones."""
    normalizado = unicodedata.normalize("NFKD", texto).encode("ascii", "ignore").decode("ascii")
    return re.sub(r"[^a-z0-9]+", "-", normalizado.lower()).strip("-")[:200]


def sql(texto: str) -> str:
    """Literal de cadena para PostgreSQL (comillas simples duplicadas)."""
    return "'" + texto.replace("'", "''") + "'"


def fecha_articulo(indice: int) -> str:
    """Fecha fija de publicacion: la del articulo mas reciente menos un multiplo de dias."""
    from datetime import datetime, timedelta

    base = datetime.fromisoformat(FECHA_BASE)
    return (base - timedelta(days=indice * DIAS_ENTRE_ARTICULOS)).isoformat(sep=" ")


def main() -> int:
    salida: list[str] = [
        "-- ============================================================",
        "-- V3 — Contenido de ejemplo del sitio",
        "--",
        "-- Generado por tools/seed_content.py: no editar a mano.",
        "-- Todo se inserta con ON CONFLICT DO NOTHING: aplicarla dos veces no cambia nada.",
        "-- ============================================================",
        "",
        "-- Categorias y etiquetas",
    ]
    for nombre, slug_categoria in CATEGORIAS:
        salida.append(
            f"INSERT INTO category (name, slug) VALUES ({sql(nombre)}, {sql(slug_categoria)}) "
            "ON CONFLICT (slug) DO NOTHING;"
        )
    for nombre in ETIQUETAS:
        salida.append(
            f"INSERT INTO tag (name, slug) VALUES ({sql(nombre)}, {sql(slug(nombre))}) "
            "ON CONFLICT (slug) DO NOTHING;"
        )

    salida.append("")
    salida.append("-- Articulos")
    for indice, articulo in enumerate(ARTICULOS):
        slug_articulo = slug(articulo["titulo"])
        fecha = fecha_articulo(indice)
        salida.append(
            "INSERT INTO article (title, slug, summary, content_md, status, category_id, "
            "published_at, created_at, updated_at)\n"
            f"VALUES ({sql(articulo['titulo'])}, {sql(slug_articulo)}, {sql(articulo['resumen'])}, "
            f"{sql(articulo['cuerpo'])}, 'PUBLICADO',\n"
            f"        (SELECT id FROM category WHERE slug = {sql(articulo['categoria'])}),\n"
            f"        {sql(fecha)}, {sql(fecha)}, {sql(fecha)})\n"
            "ON CONFLICT (slug) DO NOTHING;"
        )
        etiquetas = ", ".join(sql(e) for e in articulo["etiquetas"])
        salida.append(
            "INSERT INTO article_tag (article_id, tag_id)\n"
            f"SELECT a.id, t.id FROM article a CROSS JOIN tag t\n"
            f"WHERE a.slug = {sql(slug_articulo)} AND t.slug IN ({etiquetas})\n"
            "ON CONFLICT DO NOTHING;"
        )

    salida.append("")
    salida.append("-- Glosario")
    for termino, definicion in GLOSARIO:
        salida.append(
            f"INSERT INTO glossary_term (term, slug, definition) "
            f"VALUES ({sql(termino)}, {sql(slug(termino))}, {sql(definicion)}) "
            "ON CONFLICT (slug) DO NOTHING;"
        )

    salida.append("")
    salida.append("-- Pagina «Acerca de»: texto provisional hasta la entrevista de S4")
    salida.append(
        "INSERT INTO page (title, slug, content_md, status, published_at, updated_at)\n"
        f"VALUES ({sql(PAGINA_ACERCA_DE['titulo'])}, {sql(PAGINA_ACERCA_DE['slug'])}, "
        f"{sql(PAGINA_ACERCA_DE['contenido'])}, 'PUBLICADO', '2026-12-05 00:00:00+00', "
        "'2026-12-05 00:00:00+00')\n"
        "ON CONFLICT (slug) DO NOTHING;"
    )

    salida.append("")
    salida.append("-- DevLog: entrada de S0 (docs/CONTENIDO.md §1)")
    pasos_md = "\n".join(f"- {paso}" for paso in DEVLOG_S0["pasos"])
    metricas = json.dumps(DEVLOG_S0["metricas"])
    salida.append(
        "INSERT INTO devlog_entry (session_code, executed_on, title, summary, steps_md, metrics, status)\n"
        f"VALUES ({sql(DEVLOG_S0['sesion'])}, {sql(DEVLOG_S0['fecha'])}, {sql(DEVLOG_S0['titulo'])},\n"
        f"        {sql(DEVLOG_S0['resumen'])},\n"
        f"        {sql(pasos_md)},\n"
        f"        {sql(metricas)}::jsonb, 'PUBLICADO')\n"
        "ON CONFLICT (session_code) DO NOTHING;"
    )

    print("\n".join(salida))
    return 0


if __name__ == "__main__":
    sys.exit(main())
