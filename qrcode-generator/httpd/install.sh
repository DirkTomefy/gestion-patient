#!/bin/bash
set -e
cd "$(dirname "$(readlink -f "$0")")"

if [ "$(id -u)" -ne 0 ]; then
    echo "À lancer avec sudo : sudo $0" >&2
    exit 1
fi

install -m 644 qrcode.conf /etc/httpd/conf.d/qrcode.conf

if command -v semanage >/dev/null && [ "$(getenforce)" != "Disabled" ]; then
    semanage port -l | grep -qE '^http_port_t .*\b7753\b' || semanage port -a -t http_port_t -p tcp 7753
    semanage fcontext -l | grep -qF '/usr/local/cdn(/.*)?' || semanage fcontext -a -t httpd_sys_content_t '/usr/local/cdn(/.*)?'
    restorecon -R /usr/local/cdn
fi

httpd -t
systemctl restart httpd
echo "QR codes servis sur http://localhost:7753/"
