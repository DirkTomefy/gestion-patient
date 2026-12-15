#!/bin/bash
set -e
cd "$(dirname "$(readlink -f "$0")")"

MYSQL_CONTAINER="${MYSQL_CONTAINER:-tomefy-sql}"
RABBITMQ_CONTAINER="${RABBITMQ_CONTAINER:-tomefy-rabbitmq}"
CDN_PORT="${CDN_PORT:-7753}"
CDN_CONF=/etc/httpd/conf.d/qrcode.conf

commande() {
    if command -v "$1" >/dev/null; then
        echo "$1"
    elif [ -x "$2" ]; then
        echo "$2"
    else
        echo "Commande introuvable : $1 ($2)" >&2
        exit 1
    fi
}

attendre() {
    local nom="$1"
    shift
    for i in $(seq 60); do
        "$@" >/dev/null 2>&1 && { echo "$nom : prêt"; return 0; }
        sleep 1
    done
    echo "$nom : pas prêt après 60 s" >&2
    exit 1
}

echo "--- MySQL ---"
"$(commande tomefy-sql-start "$HOME/.mysql/bin/tomefy-sql-start")"
attendre "MySQL" podman exec "$MYSQL_CONTAINER" mysqladmin ping

echo "--- RabbitMQ ---"
"$(commande tomefy-rabbitmq-start "$HOME/.rabbitmq/bin/tomefy-rabbitmq-start")"
attendre "RabbitMQ" podman exec "$RABBITMQ_CONTAINER" rabbitmq-diagnostics -q ping

echo "--- CDN (httpd, port $CDN_PORT) ---"
if [ ! -f "$CDN_CONF" ]; then
    echo "Virtualhost absent : installation (sudo demandé)"
    sudo qrcode-generator/httpd/install.sh
elif ! systemctl is-active --quiet httpd; then
    echo "httpd arrêté : démarrage (sudo demandé)"
    sudo systemctl start httpd
fi
attendre "CDN" curl -s -o /dev/null "http://localhost:$CDN_PORT/"

echo "Services prêts : MySQL ($MYSQL_CONTAINER), RabbitMQ ($RABBITMQ_CONTAINER), CDN http://localhost:$CDN_PORT/"
