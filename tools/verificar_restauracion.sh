#!/usr/bin/env bash
#
# Prueba de restauración: restaura una copia de la base de datos en un PostgreSQL efímero
# (perfil "restore" de Compose) y compara los recuentos con la base del host. También
# comprueba que la copia de los medios tiene los mismos archivos que el volumen.
# No toca la base real. Al terminar borra los dos contenedores de prueba.
#
#   tools/verificar_restauracion.sh [ruta/al/dump]
#
set -euo pipefail

PROYECTO="${RBC_PROYECTO:-$HOME/Webs/redesblockchain.com}"
DESTINO="${RBC_BACKUPS:-$HOME/rbc-backups}"
BASE="${RBC_BASE:-redesblockchain}"
COMPOSE=(docker compose -f "$PROYECTO/docker-compose.yml" -f "$PROYECTO/docker-compose.vps.yml")
DUMP="${1:-$(ls -1t "$DESTINO/rbc-$BASE-"*.dump 2>/dev/null | head -1 || true)}"
MEDIOS="$(ls -1t "$DESTINO/rbc-media-"*.tar.gz 2>/dev/null | head -1 || true)"

if [ -z "$DUMP" ] || [ ! -f "$DUMP" ]; then
    echo "No hay ninguna copia de la base de datos en $DESTINO. Ejecuta antes tools/backup.sh."
    exit 1
fi
DUMP="$(realpath "$DUMP")"

# Los mismos recuentos en la base original y en la restaurada.
export RBC_CONSULTA="SELECT (SELECT count(*) FROM flyway_schema_history) || ' migraciones, ' ||
       (SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public') || ' tablas, ' ||
       (SELECT count(*) FROM article) || ' articulos, ' ||
       (SELECT count(*) FROM app_user) || ' usuarios, ' ||
       (SELECT count(*) FROM contact_message) || ' mensajes, ' ||
       (SELECT count(*) FROM subscriber) || ' suscriptores, ' ||
       (SELECT count(*) FROM audit_log) || ' rastros, ' ||
       (SELECT COALESCE(sum(views), 0) FROM page_view) || ' visitas'"
original="$(psql -d "$BASE" -Atc "$RBC_CONSULTA")"
echo "base original:    $original"

export RBC_DUMP="$DUMP"
export RBC_ESPERADO="$original"
export RBC_UID="$(id -u)"
export RBC_GID="$(id -g)"
estado=0
"${COMPOSE[@]}" --profile restore up restore --abort-on-container-exit --exit-code-from restore || estado=$?
# -s detiene el que siga en marcha: sin él, el PostgreSQL efímero se quedaba encendido.
"${COMPOSE[@]}" --profile restore rm -f -s restore restore-db > /dev/null

# Medios: la copia es un tar con el contenido del volumen.
if [ -n "$MEDIOS" ] && [ -f "$MEDIOS" ]; then
    enCopia="$(tar -tzf "$MEDIOS" | sort | md5sum | cut -d' ' -f1)"
    if enVolumen="$("${COMPOSE[@]}" cp app:/var/lib/rbc/media - 2>/dev/null | tar -tf - | sort | md5sum | cut -d' ' -f1)"; then
        if [ "$enCopia" = "$enVolumen" ]; then
            echo "medios: la copia coincide con el volumen ($(tar -tzf "$MEDIOS" | grep -vc '/$') archivos)"
        else
            echo "ERROR: la copia de medios no coincide con el volumen"
            estado=1
        fi
    else
        echo "AVISO: no se pudo listar el volumen de medios (¿está en marcha el contenedor rbc-app?)"
    fi
else
    echo "AVISO: no hay copia de medios en $DESTINO"
fi

exit "$estado"
