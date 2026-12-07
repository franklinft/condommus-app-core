#!/usr/bin/env bash

set -Eeuo pipefail

readonly PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$PROJECT_ROOT"

if ! command -v docker >/dev/null 2>&1; then
    echo "Docker não encontrado. Instale e inicie o Docker Desktop." >&2
    exit 1
fi

if ! docker info >/dev/null 2>&1; then
    echo "O Docker não está em execução. Inicie o Docker Desktop." >&2
    exit 1
fi

docker compose up -d postgres

echo "Aguardando PostgreSQL ficar disponível..."
for attempt in $(seq 1 30); do
    if docker compose exec -T postgres \
        pg_isready -U postgres -d condomus >/dev/null 2>&1; then
        echo "PostgreSQL disponível em localhost:5432."
        break
    fi

    if [ "$attempt" -eq 30 ]; then
        echo "PostgreSQL não ficou disponível a tempo." >&2
        docker compose logs --tail 40 postgres >&2
        exit 1
    fi

    sleep 1
done

exec ./gradlew :app:bootRun --args="--spring.profiles.active=local"
