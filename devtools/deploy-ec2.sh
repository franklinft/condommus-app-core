#!/usr/bin/env bash

set -euo pipefail

AWS_PROFILE="${AWS_PROFILE:-condomus-dev}"
AWS_REGION="${AWS_REGION:-us-east-1}"
AWS_ACCOUNT_ID="${AWS_ACCOUNT_ID:-994452066684}"
ECR_REPOSITORY="${ECR_REPOSITORY:-condomus-backend-dev}"
EC2_INSTANCE_ID="${EC2_INSTANCE_ID:-i-0c37818ddc3f00eb5}"
REMOTE_COMPOSE_DIR="${REMOTE_COMPOSE_DIR:-/opt/condomus}"
COMPOSE_SERVICE="${COMPOSE_SERVICE:-backend}"
IMAGE_TAG="${IMAGE_TAG:-$(date -u +%Y%m%d%H%M%S)}"
IMAGE_URI="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPOSITORY}"
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

require_command() {
    if ! command -v "$1" >/dev/null 2>&1; then
        echo "Comando obrigatório não encontrado: $1" >&2
        exit 1
    fi
}

require_command aws
require_command docker

echo "Validando identidade AWS..."
aws sts get-caller-identity \
    --profile "$AWS_PROFILE" \
    --region "$AWS_REGION" \
    >/dev/null

echo "Validando acesso à EC2 via SSM..."
aws ssm describe-instance-information \
    --profile "$AWS_PROFILE" \
    --region "$AWS_REGION" \
    --filters "Key=InstanceIds,Values=${EC2_INSTANCE_ID}" \
    --query 'InstanceInformationList[0].PingStatus' \
    --output text

echo "Autenticando no ECR..."
aws ecr get-login-password \
    --profile "$AWS_PROFILE" \
    --region "$AWS_REGION" |
    docker login \
        --username AWS \
        --password-stdin "$IMAGE_URI"

echo "Gerando imagem ${IMAGE_URI}:${IMAGE_TAG}..."
cd "$PROJECT_ROOT"
docker build \
    --platform linux/amd64 \
    --tag "${IMAGE_URI}:${IMAGE_TAG}" \
    --tag "${IMAGE_URI}:latest" \
    .

echo "Publicando imagens no ECR..."
docker push "${IMAGE_URI}:${IMAGE_TAG}"
docker push "${IMAGE_URI}:latest"

REMOTE_SCRIPT=$(cat <<EOF
set -euo pipefail
cd "$REMOTE_COMPOSE_DIR"
aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "$IMAGE_URI"
sed -i -E "s#^([[:space:]]*image: ).*#\1${IMAGE_URI}:latest#" docker-compose.yml
docker-compose pull "$COMPOSE_SERVICE"
docker-compose up -d "$COMPOSE_SERVICE"
docker-compose ps "$COMPOSE_SERVICE"
EOF
)

echo "Atualizando ${COMPOSE_SERVICE} na EC2 ${EC2_INSTANCE_ID}..."
PARAMETERS_JSON="$(
    printf '%s\n' "$REMOTE_SCRIPT" |
        python3 -c 'import json, sys; print(json.dumps({"commands": sys.stdin.read().splitlines()}))'
)"
COMMAND_ID="$(
    aws ssm send-command \
        --profile "$AWS_PROFILE" \
        --region "$AWS_REGION" \
        --instance-ids "$EC2_INSTANCE_ID" \
        --document-name "AWS-RunShellScript" \
        --parameters "$PARAMETERS_JSON" \
        --query 'Command.CommandId' \
        --output text
)"

while true; do
    STATUS="$(
        aws ssm get-command-invocation \
            --profile "$AWS_PROFILE" \
            --region "$AWS_REGION" \
            --command-id "$COMMAND_ID" \
            --instance-id "$EC2_INSTANCE_ID" \
            --query 'Status' \
            --output text
    )"

    case "$STATUS" in
        Success)
            aws ssm get-command-invocation \
                --profile "$AWS_PROFILE" \
                --region "$AWS_REGION" \
                --command-id "$COMMAND_ID" \
                --instance-id "$EC2_INSTANCE_ID" \
                --query 'StandardOutputContent' \
                --output text
            echo "Deploy concluído. Imagem: ${IMAGE_URI}:${IMAGE_TAG}"
            break
            ;;
        Failed|Cancelled|TimedOut|Cancelling)
            aws ssm get-command-invocation \
                --profile "$AWS_PROFILE" \
                --region "$AWS_REGION" \
                --command-id "$COMMAND_ID" \
                --instance-id "$EC2_INSTANCE_ID" \
                --query '{status:Status,error:StandardErrorContent,output:StandardOutputContent}' \
                --output json
            exit 1
            ;;
        *)
            sleep 5
            ;;
    esac
done
