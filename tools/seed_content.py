#!/usr/bin/env python3
"""Genera el dataset de ejemplo del sitio (articulos, categorias y glosario).

Salida: JSON en stdout, listo para cargarse con el endpoint de administracion
o para insertarse en la base de datos durante el desarrollo.

Uso:
    python3 tools/seed_content.py > seed.json
"""
from __future__ import annotations

import json
import sys
from datetime import datetime, timedelta, timezone

CATEGORIAS = [
    ("Protocolos", "protocolos"),
    ("Regulacion", "regulacion"),
    ("Infraestructura", "infraestructura"),
    ("Seguridad", "seguridad"),
]
ARTICULOS = [
    {
        "titulo": "Como funciona un protocolo de ahorro sobre una cadena federada",
        "resumen": "Introduccion a los protocolos de ahorro y prestamo anclados en una red federada.",
        "categoria": "protocolos",
        "cuerpo": (
            "# Como funciona un protocolo de ahorro\n\n"
            "Un protocolo de ahorro reparte el capital entre prestamistas y ahoristas sin "
            "intermediario, sobre una red federada donde el consenso se alcanza por mineralization.\n\n"
            "## Puntos clave\n\n"
            "- El dinero nunca sale de la cadena: se representa como saldo delegable.\n"
            "- La tasa la fija el mercado y el contrato la hace determinista.\n"
            "- La liquidacion se dispara por bloques, no por horas.\n"
        ),
    },
    {
        "titulo": "Aave: como un protocolo de lending mueve capital entre depositos y prestamos",
        "resumen": "Como funciona el lending DeFi sobre Ethereum: depositos, prestamos, tasa de interes y liquidacion.",
        "categoria": "protocolos",
        "cuerpo": (
            "# Lending DeFi sobre Ethereum\n\n"
            "Un protocolo de lending como Aave recibe depositos de quien busca rendimiento y los "
            "presta a quien acepta pagar interes, sin intermediario y con la liquidacion como "
            "mecanismo de garantia.\n\n"
            "## Puntos clave\n\n"
            "- El deposito nunca sale del contrato: se representa como saldo delegable.\n"
            "- La tasa de interes la fija el uso del mercado y el contrato la aplica de forma determinista.\n"
            "- La liquidacion se dispara por bloque cuando la garantia deja de cubrir la deuda.\n"
            "- El colateral se bloquea y se desbloquea con la posicion del usuario.\n"
        ),
    },
    {
        "titulo": "Auditoria de contratos: que revisar antes de desplegar",
        "resumen": "Checklist practico de auditoria de contratos digitales y gestion de vulnerabilidades.",
        "categoria": "seguridad",
        "cuerpo": (
            "# Auditoria de contratos\n\n"
            "Antes de desplegar un contrato hay cuatro preguntas: quien puede llamar cada funcion, "
            "como se mueven los fondos, que pasa ante una excepcion y quien puede actualizarlo.\n\n"
            "- Permisos minimos.\n"
            "- Eventos para todo cambio de estado.\n"
            "- Pausables cuando el dano es recuperable.\n"
            "- Sin claves privadas en el despliegue.\n"
        ),
    },
    {
        "titulo": "Legislacion y protocolos: que esperar",
        "resumen": "Como la regulacion financiera se esta alineando con los protocolos de finanzas.",
        "categoria": "regulacion",
        "cuerpo": (
            "# Legislacion y protocolos\n\n"
            "La regulacion avanza mas lento que la tecnologia, y esa asimetria define el margen "
            "de operacion de un protocolo de finanzas hasta que aparece su primera auditoria "
            "regulatoria.\n"
        ),
    },
]

GLOSARIO = [
    ("DeFi", "Finanzas descentralizadas: protocolos que operan sobre una cadena publica sin intermediario."),
    ("Contrato inteligente", "Codigo desplegado en una cadena que ejecuta logica de forma determinista."),
    ("Deposito", "Activo bloqueado en un protocolo para generar rendimiento."),
    ("Prestamo", "Activo tomado contra colateral, con interes y liquidacion."),
    ("Colateral", "Garantia que respalda un prestamo y que se liquida si la posicion deja de ser solvent."),
    ("Liquidacion", "Proceso por el que se ejecuta la garantia de una posicion insolventa."),
]


def main() -> int:
    ahora = datetime.now(timezone.utc)
    articulos = []
    for indice, articulo in enumerate(ARTICULOS):
        publicado = ahora - timedelta(days=indice * 3)
        articulos.append(
            {
                "titulo": articulo["titulo"],
                "slug": articulo["titulo"].lower().replace(" ", "-")[:200],
                "resumen": articulo["resumen"],
                "contenidoMd": articulo["cuerpo"],
                "categoria": articulo["categoria"],
                "estado": "PUBLICADO",
                "publishedAt": publicado.isoformat(),
            }
        )

    dataset = {
        "categorias": [{"nombre": n, "slug": s} for n, s in CATEGORIAS],
        "articulos": articulos,
        "glosario": [{"termino": t, "definicion": d} for t, d in GLOSARIO],
    }
    json.dump(dataset, sys.stdout, ensure_ascii=False, indent=2)
    sys.stdout.write("\n")
    return 0


if __name__ == "__main__":
    sys.exit(main())
