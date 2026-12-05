#!/bin/sh
set -eu
psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" -v app_password="$DB_PASSWORD" -f /docker-entrypoint-initdb.d/schema.sql.disabled
