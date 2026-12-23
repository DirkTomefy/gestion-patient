#!/bin/bash
set -e
cd "$(dirname "$(readlink -f "$0")")"

TOMCAT_PATH="${TOMCAT_PATH:-/home/tomefydirk/Documents/deploy/tomcat}"
MYSQL_CONTAINER="${MYSQL_CONTAINER:-tomefy-sql}"
RABBITMQ_CONTAINER="${RABBITMQ_CONTAINER:-tomefy-rabbitmq}"

podman start "$MYSQL_CONTAINER" "$RABBITMQ_CONTAINER" >/dev/null
for i in $(seq 30); do
    podman exec "$MYSQL_CONTAINER" mysqladmin ping >/dev/null 2>&1 && break
    sleep 1
done

./deploy.sh

if pgrep -f "catalina.home=$TOMCAT_PATH" >/dev/null; then
    echo "Tomcat tourne déjà : application redéployée"
    exit 0
fi

if ss -Hltn 'sport = :9080' | grep -q .; then
    echo "Le port 9080 est déjà pris par un autre programme : Tomcat ne peut pas démarrer" >&2
    exit 1
fi

exec "$TOMCAT_PATH/bin/catalina.sh" run
