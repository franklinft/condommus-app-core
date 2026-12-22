#!/usr/bin/env bash

set -euo pipefail

AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_PROFILE="${AWS_PROFILE:-}"
AWS_ACCOUNT_ID="${AWS_ACCOUNT_ID:-994452066684}"
ECR_REPOSITORY="${ECR_REPOSITORY:-condomus-backend-prod}"
ECS_CLUSTER="${ECS_CLUSTER:?Defina ECS_CLUSTER com o nome ou ARN do cluster}"
ECS_SERVICE="${ECS_SERVICE:?Defina ECS_SERVICE com o nome do service}"
ECS_CONTAINER_NAME="${ECS_CONTAINER_NAME:-backend}"
IMAGE_TAG="${IMAGE_TAG:-$(date -u +%Y%m%d%H%M%S)}"
IMAGE_URI="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPOSITORY}:${IMAGE_TAG}"
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TASK_DEFINITION_JSON="$(mktemp)"
REGISTERED_TASK_DEFINITION_JSON="$(mktemp)"

cleanup() {
    rm -f "$TASK_DEFINITION_JSON" "$REGISTERED_TASK_DEFINITION_JSON"
}
trap cleanup EXIT

require_command() {
    if ! command -v "$1" >/dev/null 2>&1; then
        echo "Comando obrigatório não encontrado: $1" >&2
        exit 1
    fi
}

require_command aws
require_command docker
require_command jq

AWS_CLI=(aws --region "$AWS_REGION")
if [[ -n "$AWS_PROFILE" ]]; then
    AWS_CLI+=(--profile "$AWS_PROFILE")
fi

echo "Validando identidade AWS..."
"${AWS_CLI[@]}" sts get-caller-identity >/dev/null

echo "Autenticando no ECR..."
"${AWS_CLI[@]}" ecr get-login-password |
    docker login \
        --username AWS \
        --password-stdin "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

echo "Gerando imagem ${IMAGE_URI}..."
cd "$PROJECT_ROOT"
docker build \
    --platform linux/amd64 \
    --tag "$IMAGE_URI" \
    .

echo "Publicando imagem..."
docker push "$IMAGE_URI"

echo "Obtendo task definition ativa..."
CURRENT_TASK_DEFINITION="$(
    "${AWS_CLI[@]}" ecs describe-services \
        --cluster "$ECS_CLUSTER" \
        --services "$ECS_SERVICE" \
        --query 'services[0].taskDefinition' \
        --output text
)"

if [[ -z "$CURRENT_TASK_DEFINITION" || "$CURRENT_TASK_DEFINITION" == "None" ]]; then
    echo "Não foi possível localizar a task definition do service ${ECS_SERVICE}." >&2
    exit 1
fi

"${AWS_CLI[@]}" ecs describe-task-definition \
    --task-definition "$CURRENT_TASK_DEFINITION" \
    --query 'taskDefinition' \
    --output json >"$TASK_DEFINITION_JSON"

jq \
    --arg image "$IMAGE_URI" \
    --arg container "$ECS_CONTAINER_NAME" \
    '
    del(
        .taskDefinitionArn,
        .revision,
        .status,
        .requiresAttributes,
        .compatibilities,
        .registeredAt,
        .registeredBy
    )
    | (.containerDefinitions[] | select(.name == $container) | .image) = $image
    | (
        .containerDefinitions[]
        | select(.name == $container)
        | .environment
      ) |= (
        if . == null then
            [{"name": "INVITATION_CREATED_CONSUMER_ENABLED", "value": "false"}]
        elif any(.[]; .name == "INVITATION_CREATED_CONSUMER_ENABLED") then
            map(
                if .name == "INVITATION_CREATED_CONSUMER_ENABLED"
                then .value = "false"
                else .
                end
            )
        else
            . + [{"name": "INVITATION_CREATED_CONSUMER_ENABLED", "value": "false"}]
        end
      )
    ' "$TASK_DEFINITION_JSON" >"$REGISTERED_TASK_DEFINITION_JSON"

if ! jq -e --arg container "$ECS_CONTAINER_NAME" \
    'any(.containerDefinitions[]; .name == $container)' \
    "$REGISTERED_TASK_DEFINITION_JSON" >/dev/null; then
    echo "Container ${ECS_CONTAINER_NAME} não foi encontrado na task definition." >&2
    exit 1
fi

echo "Registrando nova revisão da task definition..."
NEW_TASK_DEFINITION="$(
    "${AWS_CLI[@]}" ecs register-task-definition \
        --cli-input-json "file://${REGISTERED_TASK_DEFINITION_JSON}" \
        --query 'taskDefinition.taskDefinitionArn' \
        --output text
)"

echo "Atualizando ${ECS_SERVICE}..."
"${AWS_CLI[@]}" ecs update-service \
    --cluster "$ECS_CLUSTER" \
    --service "$ECS_SERVICE" \
    --task-definition "$NEW_TASK_DEFINITION" \
    --force-new-deployment \
    --query 'service.serviceName' \
    --output text

echo "Aguardando o serviço estabilizar..."
"${AWS_CLI[@]}" ecs wait services-stable \
    --cluster "$ECS_CLUSTER" \
    --services "$ECS_SERVICE"

echo "Deploy ECS concluído: ${NEW_TASK_DEFINITION}"
