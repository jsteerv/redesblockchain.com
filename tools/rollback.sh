#!/usr/bin/env bash
#
# Rollback: vuelve a la imagen de un commit anterior, por su SHA, y deja el contenedor
# en marcha. La imagen tiene que existir en GHCR (el CI publica una por cada push a main).
#
#   tools/rollback.sh <sha-del-commit>
#
# Para volver a la última versión: docker compose pull && docker compose up -d --no-build
# (con las dos -f que indica docs/OPERACION.md).
set -euo pipefail

SHA="${1:?Uso: tools/rollback.sh <sha-del-commit>}"
PROYECTO="${RBC_PROYECTO:-$HOME/Webs/redesblockchain.com}"
OVERRIDE="$PROYECTO/.rollback.yml"

# Override temporal: fija la imagen por SHA. No se toca docker-compose.vps.yml.
cat > "$OVERRIDE" <<YAML
# Generado por tools/rollback.sh el $(date -u +%FT%TZ). Se puede borrar al volver a la última versión.
services:
  app:
    image: ghcr.io/jsteerv/redesblockchain.com:$SHA
    pull_policy: if_not_present
    environment:
      # La base puede tener migraciones que esta imagen no conoce (las de una versión
      # posterior). Sin esto, Flyway no la deja arrancar.
      SPRING_FLYWAY_IGNORE_MISSING_MIGRATIONS: "true"
YAML

docker compose -f "$PROYECTO/docker-compose.yml" -f "$PROYECTO/docker-compose.vps.yml" \
    -f "$OVERRIDE" up -d --no-build
echo "Imagen $SHA desplegada. Comprueba el estado con: docker inspect rbc-app --format '{{.State.Health.Status}}'"
