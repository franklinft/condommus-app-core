# Quickstart local

## Pré-requisitos

- Docker Desktop em execução.
- JDK 23.
- Gradle Wrapper disponível.

## Iniciar banco e aplicação com Docker Compose

```bash
cd /Users/franklinfarias/Documents/arquitetura-de-software/condommus-app-core
docker compose up --build
```

O backend ficará disponível em `http://localhost:8080` e o PostgreSQL em
`localhost:5432`. As credenciais do Compose são somente para desenvolvimento.
O health check fica disponível em `http://localhost:8080/actuator/health`.

Convites autenticados são vinculados ao `personId` presente no token JWT e
listados, revogados e autorizados somente dentro do par `accountId`/`personId`.

O administrador global é persistido em `global_admins`; o bootstrap, o login e
a emissão de JWT dessa identidade não usam `users`. Não crie um administrador
global em `users`: todo registro de `users` deve continuar associado a uma
`person_id`, cuja `tenant_id` deriva o contexto operacional.
A migration `V2__scope_visitor_invitations_to_person.sql` remove convites
anteriores antes de adicionar essa regra de ownership.

Quando a criação é feita sem o header `Origin`, a URL pública usa
`APP_PUBLIC_ORIGIN`. Em produção, esse valor deve ser
`https://condommus.com.br`.

Datas de convites são criadas e validadas no fuso `America/Sao_Paulo`.

Para iniciar somente o banco e executar a aplicação pelo Gradle:

```bash
cd /Users/franklinfarias/Documents/arquitetura-de-software/condommus-app-core
./devtools/start-local.sh
```

## Criar tenant

```bash
curl --request POST \
  --url http://localhost:8080/v1/tenants \
  --header 'Content-Type: application/json' \
  --data '{"name":"Residencial Milano 1"}'
```

## Listar tenants

```bash
curl --request GET \
  --url http://localhost:8080/v1/tenants \
  --header 'Authorization: Bearer SEU_ACCESS_TOKEN'
```

## Autenticar

```bash
curl --request POST \
  --url http://localhost:8080/v1/auth/token \
  --header 'Content-Type: application/json' \
  --data '{"email":"usuario@exemplo.com","password":"senha"}'
```

## Validar build

```bash
./gradlew clean build
```

## Publicar na AWS

O script abaixo gera a imagem do backend, publica as tags `latest` e
versionada no ECR e atualiza o serviço `backend` do Docker Compose na EC2 via
SSM:

```bash
./devtools/deploy-ec2.sh
```

Variáveis opcionais:

```bash
AWS_PROFILE=condomus-dev \
AWS_REGION=us-east-1 \
ECR_REPOSITORY=condomus-backend-dev \
EC2_INSTANCE_ID=i-0c37818ddc3f00eb5 \
REMOTE_COMPOSE_DIR=/opt/condomus \
COMPOSE_SERVICE=backend \
./devtools/deploy-ec2.sh
```

Para publicar no ECS usando a task definition já associada ao serviço:

```bash
AWS_PROFILE=condomus-prod \
AWS_REGION=us-east-1 \
ECS_CLUSTER=condomus-prod \
ECS_SERVICE=backend \
ECS_CONTAINER_NAME=backend \
ECR_REPOSITORY=condomus-backend-prod \
./devtools/deploy-ecs.sh
```

O script registra uma nova revisão da task definition com a imagem publicada e
força `INVITATION_CREATED_CONSUMER_ENABLED=false`, sem alterar as demais
variáveis do container.

## Alternar mocks e backend

O mock server permanece disponível para desenvolvimento isolado do frontend.

Para usar os mocks:

```env
NEXT_PUBLIC_USE_MOCKS=true
```

Para usar o backend local:

```env
NEXT_PUBLIC_USE_MOCKS=false
NEXT_PUBLIC_API_URL=http://localhost:8080
```

Depois de alterar variáveis `NEXT_PUBLIC_*`, reinicie o Next.js.
