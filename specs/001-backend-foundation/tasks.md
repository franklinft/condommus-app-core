# Tarefas

## Fundação

- [x] Configurar Spring Boot, Gradle e PostgreSQL local.
- [x] Criar `docker-compose.yml` e `devtools/start-local.sh`.
- [x] Adicionar Dockerfile multi-stage para o backend.
- [x] Adicionar serviço backend ao Docker Compose.
- [x] Expor `/actuator/health` para health checks do ALB.
- [x] Criar models de tenant, usuário, morador, convite e encomenda.
- [x] Criar ports de repositories.
- [x] Criar adapters JPA dos repositories.

## Tenants e autenticação

- [x] Criar `TenantController`.
- [x] Criar `TenantUseCase`.
- [ ] Criar DTOs de erro padronizados.
- [ ] Criar fluxo completo de usuário e associação account/tenant.
- [x] Ajustar `/v1/auth/token` para retornar somente tokens e incluir o
  contexto multi-tenant no JWT.
- [x] Expor `GET /v1/auth/profile` derivando o perfil do Bearer Token.
- [x] Expor papel e permissões derivadas no perfil de usuário do tenant.
- [x] Representar o administrador global com `ALL` e autorizar
  listagem/criação global de tenants (etapa seguinte).
- [x] Criar schema, entidade JPA e port/repository exclusivos para
  `global_admins`, mantendo `users.person_id` obrigatório e a associação em
  `persons.tenant_id`.
- [x] Centralizar constantes no padrão `KEY_*` e filtrar permissões por toggles
  de feature na derivação por papel.
- [x] Adicionar autorização explícita de account ativa e coerência
  account/tenant no contexto JWT.
- [x] Criar bootstrap local de administrador global em `global_admins`.
- [x] Autorizar admin global por `scope`, usuários operacionais por
  `accountId` + `tenantId`, e exigir account ativa.

## Domínios funcionais

- [x] Criar use case e controller de moradores.
- [x] Criar use case de criação e listagem de encomendas.
- [x] Criar use cases de convite e revogação.
- [x] Restringir convites ao `tenantId` e `personId` autenticados.
- [x] Criar use case de validação idempotente de QR Code.
- [x] Criar autorização de chegada pelo morador.
- [x] Criar sincronização offline.
- [x] Permitir que administradores globais consultem convites informando o
  `tenantId` no header.

## Integração frontend

- [x] Manter mock server e mocks de domínio para desenvolvimento isolado.
- [x] Adicionar chave `NEXT_PUBLIC_USE_MOCKS` para alternar mock e backend.
- [ ] Trocar as relações do frontend para os endpoints reais.
- [ ] Criar cenários de quickstart com `NEXT_PUBLIC_USE_MOCKS=false`.

## Persistência e qualidade

- [x] Tornar `accounts` a raiz de negócio, associar cada tenant a exatamente
  uma account e remover o status duplicado de tenants com migration explícita.

- [x] Definir arquitetura CQRS incremental com PostgreSQL compartilhado.
- [x] Migrar o isolamento de schemas dinâmicos para tabelas compartilhadas com
  `account_id`.
- [x] Remover provisionamento de tabelas e migração de dados do fluxo de
  criação de tenant.
- [x] Adicionar migrations do schema compartilhado, índices e constraints
  account-scoped.
- [x] Resetar o banco local e aplicar as migrations a partir de um schema vazio.
- [x] Validar o health check após a aplicação das migrations.
- [x] Separar ports e handlers de commands e queries para convites.
- [x] Migrar as operações de escrita de convites para command handler.
- [x] Migrar as operações de leitura de convites para query handler.
- [x] Criar projeção de leitura para consulta pública de convites.
- [x] Substituir `ddl-auto: update` por Flyway em ambientes não locais.
- [x] Criar migration de ownership por pessoa para convites.
- [x] Registrar visitas no PostgreSQL durante a validação do QR Code.
- [x] Garantir idempotência por `validationId` e bloqueio transacional do convite.
- [x] Criar endpoints autenticados de alertas e atendimento da portaria.
- [ ] Publicar eventos de visita via SQS após provisionamento da infraestrutura.
- [ ] Criar testes unitários de regras de transição.
- [ ] Criar testes de integração com PostgreSQL.
- [ ] Adicionar auditoria e correlation ID.
- [ ] Remover permissões públicas de bootstrap em produção.
