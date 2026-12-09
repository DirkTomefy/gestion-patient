#!/bin/bash
set -e
cd "$(dirname "$(readlink -f "$0")")"

RABBITMQ_CONTAINER="${RABBITMQ_CONTAINER:-tomefy-rabbitmq}"
ENV_FILE="${ENV_FILE:-../.env}"

if [ ! -f "$ENV_FILE" ]; then
    echo "Configuration introuvable : $ENV_FILE (copier ../.env.sample en ../.env)" >&2
    exit 1
fi

podman start "$RABBITMQ_CONTAINER" >/dev/null
mvn -q -B package
exec java -jar target/qrcode-generator.jar "${@:---listen}" "$ENV_FILE"
