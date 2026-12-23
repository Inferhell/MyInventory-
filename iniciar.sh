#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

docker info >/dev/null 2>&1 || { echo "Docker no responde. Abre Docker e intenta de nuevo."; exit 1; }

touch .env
[ -z "$(tail -c1 .env)" ] || echo >> .env
for key in DB_PASSWORD ADMIN_PASSWORD SUPERVISOR_PASSWORD EMPLOYEE_PASSWORD; do
    if ! grep -q "^$key=." .env; then
        grep -v "^$key=" .env > .env.tmp || true
        echo "$key=$(od -An -N8 -tx1 /dev/urandom | tr -d ' \n')" >> .env.tmp
        mv .env.tmp .env
    fi
done

echo "Iniciando MyInventory (la primera vez tarda varios minutos)..."
docker compose up -d --build --wait || { echo "No se pudo iniciar. Revisa: docker compose logs"; exit 1; }

echo
echo "Listo:    http://localhost:5173"
echo "Usuario:  admin@myinventory.com"
echo "Clave:    $(grep '^ADMIN_PASSWORD=' .env | cut -d= -f2- | tr -d '\r')"
echo "(Las demás claves están en el archivo .env)"
