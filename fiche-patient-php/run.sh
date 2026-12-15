#!/bin/bash
set -e
cd "$(dirname "$(readlink -f "$0")")"

PORT="${PORT:-8090}"
MYSQL_CONTAINER="${MYSQL_CONTAINER:-tomefy-sql}"

if [ ! -f ../main-app/.env ]; then
    echo "Configuration introuvable : ../main-app/.env (copier ../main-app/.env.sample en ../main-app/.env)" >&2
    exit 1
fi

podman start "$MYSQL_CONTAINER" >/dev/null
echo "Fiche patient : http://localhost:$PORT/"
exec php -S "127.0.0.1:$PORT" -t public public/index.php
