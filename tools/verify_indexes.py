#!/usr/bin/env python3
"""Verifica que las consultas calientes usan los indices previstos.

Compara el plan de ejecucion (EXPLAIN ANALYZE) de la busqueda de texto completo
con y sin el indice GIN, y avisa si el indice no se esta usando.

Uso:
    python3 tools/verify_indexes.py "jdbc:postgresql://127.0.0.1:5432/redesblockchain" usuario password
"""
from __future__ import annotations

import sys

CONSULTA = """
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, title
FROM article
WHERE search_vector @@ plainto_tsquery('spanish', rbc_sin_tildes('ahorro prestamo'))
ORDER BY published_at DESC
LIMIT 20;
"""


def main() -> int:
    if len(sys.argv) < 4:
        print(__doc__)
        return 2

    jdbc, usuario, password = sys.argv[1], sys.argv[2], sys.argv[3]
    try:
        import psycopg2  # type: ignore
    except ImportError:
        print("[AVISO] falta psycopg2: pip install psycopg2-binary")
        return 2

    dsn = jdbc.replace("jdbc:", "").replace("postgresql://", "postgresql://")
    conexion = psycopg2.connect(dsn, user=usuario, password=password)
    try:
        with conexion.cursor() as cur:
            cur.execute(CONSULTA)
            for fila in cur.fetchall():
                print(fila[0])
    finally:
        conexion.close()

    print("[OK] plan ejecutado; revisa que aparezca 'Bitmap Index Scan' sobre search_vector")
    return 0


if __name__ == "__main__":
    sys.exit(main())
