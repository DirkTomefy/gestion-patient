#!/bin/bash
set -e
cd "$(dirname "$(readlink -f "$0")")"

RABBITMQ_CONTAINER="${RABBITMQ_CONTAINER:-tomefy-rabbitmq}"

if [ ! -f ../.env ]; then
    echo "Configuration introuvable : ../.env (copier ../.env.sample en ../.env)" >&2
    exit 1
fi

podman start "$RABBITMQ_CONTAINER" >/dev/null
mvn -q -B package
cd ..
exec java -jar qrcode-generator/target/qrcode-generator.jar
