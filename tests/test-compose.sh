#!/usr/bin/env bash
# À exécuter dans une installation de TP dédiée, port 8080 libre.
set -euo pipefail
cd "$(dirname -- "${BASH_SOURCE[0]}")/.."
command -v docker >/dev/null
command -v curl >/dev/null
command -v python3 >/dev/null
base=http://127.0.0.1:8080
wait_up(){
    for ((i=0;i<120;i++)); do
        if curl -fsS "$base/actuator/health" 2>/dev/null | grep -q '"UP"'; then return 0; fi
        sleep 2
    done
    docker compose logs --tail=100 >&2
    return 1
}
docker compose up -d --build
wait_up
curl -fsS "$base/api/status" | python3 -c 'import json,sys; assert json.load(sys.stdin)["database"]=="MySQL"'
name="Test persistance $(date +%s)"
id="$(curl -fsS -X POST "$base/api/products" -H 'Content-Type: application/json' -d "{\"name\":\"$name\",\"price\":12.50}" | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')"
docker compose down
docker compose up -d
wait_up
curl -fsS "$base/api/products/$id" | python3 -c 'import json,sys; p=json.load(sys.stdin); assert p["name"]==sys.argv[1] and p["price"]==12.5; print(p)' "$name"
curl -fsS -X DELETE "$base/api/products/$id"
echo 'MySQL et persistance du volume vérifiés.'
