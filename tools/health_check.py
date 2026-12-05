#!/usr/bin/env python3
"""Verifica que la aplicacion responde y que la base de datos esta accesible.

Uso:
    python3 tools/health_check.py --url http://localhost:8090/actuator/health
"""
from __future__ import annotations

import argparse
import json
import sys
import urllib.error
import urllib.request


def check(url: str, timeout: float) -> int:
    try:
        with urllib.request.urlopen(url, timeout=timeout) as response:
            body = response.read().decode("utf-8", errors="replace")
    except urllib.error.HTTPError as exc:
        print(f"[FALLO] {url} devolvio HTTP {exc.code}")
        return 1
    except urllib.error.URLError as exc:
        print(f"[FALLO] {url} no respondio: {exc.reason}")
        return 1
    except OSError as exc:
        # La conexion se corto a mitad de la respuesta (tipico con la app arrancando).
        print(f"[FALLO] {url} no respondio: {exc}")
        return 1

    try:
        payload = json.loads(body)
    except json.JSONDecodeError:
        print(f"[FALLO] {url} devolvio un cuerpo que no es JSON")
        return 1

    estado = payload.get("status")
    if estado == "UP":
        print(f"[OK] {url} -> {estado}")
        return 0

    print(f"[FALLO] {url} -> estado {estado}")
    return 1


def main() -> int:
    parser = argparse.ArgumentParser(description="Health check del sitio")
    parser.add_argument("--url", default="http://localhost:8090/actuator/health")
    parser.add_argument("--timeout", type=float, default=5.0)
    args = parser.parse_args()

    print(f"Verificando {args.url}...")
    return check(args.url, args.timeout)


if __name__ == "__main__":
    sys.exit(main())
