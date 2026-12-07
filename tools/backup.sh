#!/usr/bin/env bash
#
# Copia de seguridad de la base de datos del proyecto y del volumen de medios.
#
# Se ejecuta en el host, con el usuario phantom (a mano o desde cron). La base se copia
# por el socket local de PostgreSQL, con autenticación peer: no hace falta ninguna
# contraseña ni leer el .env. Los medios se copian del contenedor con `docker compose cp`.
#
#   tools/backup.sh
#
# Variables opcionales: RBC_PROYECTO, RBC_BACKUPS, RBC_BASE, RBC_RETENCION.
set -euo pipefail

PROYECTO="${RBC_PROYECTO:-$HOME/Webs/redesblockchain.com}"
DESTINO="${RBC_BACKUPS:-$HOME/rbc-backups}"
BASE="${RBC_BASE:-redesblockchain}"
RETENCION="${RBC_RETENCION:-14}"
COMPOSE=(docker compose -f "$PROYECTO/docker-compose.yml" -f "$PROYECTO/docker-compose.vps.yml")
FECHA="$(date -u +%Y%m%d-%H%M)"
DUMP="$DESTINO/rbc-$BASE-$FECHA.dump"
MEDIOS="$DESTINO/rbc-media-$FECHA.tar.gz"

# Solo el propietario puede leer las copias: contienen correos y hashes de contraseña.
umask 077
mkdir -p "$DESTINO"
echo "$(date -u +%FT%TZ) inicio de la copia $FECHA"

# 1. Base de datos. El formato custom permite verificar el archivo y restaurar por partes.
# Se guardan los propietarios y los permisos: sin ellos, una restauración real dejaría la
# base sin los GRANT que necesita la aplicación.
pg_dump --format=custom --file="$DUMP" "$BASE"
pg_restore --list "$DUMP" > /dev/null
echo "base de datos: $(du -h "$DUMP" | cut -f1) en $DUMP"

# 2. Medios: viven en un volumen de Docker y no están en la base de datos.
if "${COMPOSE[@]}" cp app:/var/lib/rbc/media - 2>/dev/null | gzip > "$MEDIOS"; then
    echo "medios: $(du -h "$MEDIOS" | cut -f1) en $MEDIOS"
else
    echo "AVISO: no se pudieron copiar los medios (¿está en marcha el contenedor rbc-app?)"
    rm -f "$MEDIOS"
fi

# 3. Retención: se conservan las últimas RETENCION copias de cada tipo.
for prefijo in "rbc-$BASE-" "rbc-media-"; do
    while IFS= read -r antiguo; do
        echo "se elimina $antiguo"
        rm -f "$antiguo"
    done < <(ls -1t "$DESTINO/$prefijo"* 2>/dev/null | tail -n +"$((RETENCION + 1))")
done

echo "$(date -u +%FT%TZ) copia terminada"
