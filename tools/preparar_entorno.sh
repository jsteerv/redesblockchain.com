#!/usr/bin/env bash
# Prepara el entorno del proyecto en el VPS.
#
# 1. Genera dos passwords aleatorios para los roles de la base de datos.
# 2. Escribe .env (permisos 600) a partir de .env.example.
# 3. Escribe /tmp/rbc_roles.sql (permisos 600) con el SQL que crea la base y los roles.
#
# No necesita sudo y no imprime ningun secret. No crea nada en la base de datos.
# Despues, el agente ejecuta el SQL (fuera de Docker, con autorizacion del propietario):
#
#   sudo -n -u postgres psql -v ON_ERROR_STOP=1 -f /tmp/rbc_roles.sql
#   shred -u /tmp/rbc_roles.sql
#
# Uso:  bash tools/preparar_entorno.sh
set -euo pipefail

cd "$(dirname "$0")/.."

SQL=/tmp/rbc_roles.sql

if [[ -e .env || -e "$SQL" ]]; then
  echo "Ya existe .env o $SQL. Borralos antes de volver a ejecutar." >&2
  exit 1
fi

command -v openssl >/dev/null || { echo "Falta openssl." >&2; exit 1; }

app_password=$(openssl rand -hex 24)
migrator_password=$(openssl rand -hex 24)

umask 077

sed \
  -e "s|^DB_URL=.*|DB_URL=jdbc:postgresql://host.docker.internal:5432/redesblockchain|" \
  -e "s|^DB_APP_PASSWORD=.*|DB_APP_PASSWORD=${app_password}|" \
  -e "s|^DB_MIGRATION_PASSWORD=.*|DB_MIGRATION_PASSWORD=${migrator_password}|" \
  .env.example > .env
chmod 600 .env

# rbc_migrator es el dueno de la base: Flyway crea el esquema con el.
# rbc_app solo conecta y, por defecto, puede leer y escribir datos (nunca DDL).
cat > "$SQL" <<SQL
-- Base de datos y roles del proyecto. Los passwords se generaron al azar.
CREATE ROLE rbc_migrator LOGIN PASSWORD '${migrator_password}';
CREATE ROLE rbc_app      LOGIN PASSWORD '${app_password}';
CREATE DATABASE redesblockchain OWNER rbc_migrator;
REVOKE ALL ON DATABASE redesblockchain FROM PUBLIC;
GRANT CONNECT ON DATABASE redesblockchain TO rbc_app;
\connect redesblockchain
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO rbc_app;
ALTER DEFAULT PRIVILEGES FOR ROLE rbc_migrator IN SCHEMA public
  GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO rbc_app;
ALTER DEFAULT PRIVILEGES FOR ROLE rbc_migrator IN SCHEMA public
  GRANT USAGE, SELECT ON SEQUENCES TO rbc_app;
SQL
chmod 600 "$SQL"

echo "Listo: .env y $SQL escritos con permisos 600. No se ha creado nada en la base de datos."
