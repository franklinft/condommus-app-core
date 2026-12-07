# Playbook de arquitetura e desenvolvimento

Este documento é a referência operacional para evoluir o backend do
Condommus App Core. Decisões novas devem preservar estas regras ou atualizar este
playbook antes da implementação.

## Arquitetura em camadas

O backend usa arquitetura hexagonal, com CQRS no nível da aplicação:

```text
REST Controller
    -> Input Port (Command Handler, Query Handler ou UseCase)
        -> Use case / application service
            -> Output Port
                -> PostgreSQL Adapter
```

### Responsabilidades

- `domain/entities`: regras e modelos de domínio, sem dependências de Spring,
  JPA, HTTP ou PostgreSQL.
- `domain/ports/input`: contratos dos casos de uso e das consultas.
- `domain/ports/output`: contratos de persistência e integrações externas.
- `usecases`: orquestração da aplicação, autorização contextual, validações e
  chamadas aos output ports.
- `adapters/inbound/rest`: transporte HTTP, autenticação recebida, headers e
  mapeamento entre DTOs e ports.
- `adapters/inbound/dtos`: contratos de entrada e saída HTTP.
- `adapters/outbound/postgres`: entities JPA, repositories Spring Data e
  implementação dos output ports.

## Regra obrigatória de dependências

Repositories nunca são chamados diretamente por controllers, DTOs ou domínio.
Toda leitura ou escrita persistida passa por um input port e sua implementação
em `usecases`.

```text
Controller -> Input Port -> UseCase -> Output Port -> Repository Adapter
```

O use case não deve devolver entity JPA nem conhecer detalhes de Spring Data.
O adapter de persistência converte entity JPA em model de domínio; o controller
converte o model em `Reply`.

## CQRS

Aplicamos CQRS incremental, sem event sourcing, mensageria, bancos separados
ou consistência eventual nesta fase.

### Commands

Commands alteram estado. Devem ter handlers explícitos e validar todas as
regras da operação:

- criação de tenant, usuário, convite e encomenda;
- revogação e autorização de convite;
- validação de convite;
- futuras ações de recebimento, retirada ou atualização de encomenda.

Um command deve:

1. receber contexto autenticado pelo backend;
2. validar tenant, identidade e permissões;
3. carregar dados necessários por output ports;
4. aplicar a transição de domínio;
5. persistir pelo output port;
6. retornar um model ou resultado de aplicação, nunca uma resposta HTTP.

### Queries

Queries são somente leitura e devem ter contratos próprios, podendo retornar
modelos de leitura ou projeções específicas:

- listagens de moradores, encomendas e convites;
- convites pendentes;
- consulta pública de convite;
- dashboard do porteiro.

Queries não devem alterar estado nem reutilizar commands apenas para buscar
dados. Quando a tela precisar de uma composição, criar um query handler para
essa visão em vez de fazer várias chamadas ao repository no controller.

Exemplo do dashboard do porteiro:

```text
ConciergeController
    -> ConciergeQueryHandler
        -> VisitorInvitationQueryPort
        -> PackageQueryPort
        -> ConciergeDashboardReply
```

O contrato pode ser composto, mas cada acesso à persistência continua atrás de
um output port e de um caso de uso de consulta. O controller apenas fornece o
contexto autenticado e serializa o resultado.

## Contexto, tenant e autorização

- O backend é a fonte de verdade para autenticação e autorização.
- Toda operação protegida deve validar bearer token e conta ativa.
- `tenantId`, `personId` e `accountId` devem ser derivados do usuário
  autenticado ou validados no caso de uso; nunca confiar em IDs do cliente.
- Toda query e todo command devem aplicar isolamento pelo `tenantId` derivado
  de `users.person_id -> persons.tenant_id`.
- A autorização por papel deve ser validada no caso de uso, não somente na UI.
- O dashboard usa os papéis `CONCIERGE` ou `ADMIN`.
- A consulta do porteiro pode visualizar dados do tenant, mas não dados de
  outros tenants.

## Convenção obrigatória de imports

Esta convenção se aplica a todo o código Kotlin do projeto, incluindo domínio,
casos de uso, adapters, controllers, testes e scripts Kotlin.

- Constantes transversais ficam em `core/constants/Constants.kt`.
- Constantes de papel seguem o padrão `ROLE_*`.
- Chaves de autorização seguem o padrão `KEY_*`, agrupadas por domínio e com
  o valor externo estável, por exemplo:

```kotlin
const val KEY_VISITOR_READ = "visitor:read"
const val KEY_PACKAGE_WRITE = "package:write"
```

- Ao usar uma constante, importar o membro diretamente:

```kotlin
import br.com.condommus.app.core.configs.Constants.KEY_PACKAGE_WRITE
```

- Não usar referências qualificadas como `Constants.KEY_PACKAGE_WRITE` no corpo
  das classes.
- Quando a chave for usada fora de `Constants.kt`, importar o membro diretamente
  mesmo que a classe `UserPermissions` também exponha um alias de compatibilidade.
- Models também devem ser importados diretamente, por exemplo:

```kotlin
import br.com.condommus.app.core.domain.entities.account.UserModel
```

- Não usar nomes de models totalmente qualificados no corpo das classes.
- Imports de classes, models e constantes devem ficar no bloco de imports do
  arquivo; não repetir o pacote completo em parâmetros, propriedades, retornos
  ou expressões.

## Controllers e contratos HTTP

Controllers:

- dependem somente de input ports;
- não contêm regras de negócio;
- não acessam JPA repositories;
- convertem headers e `AuthenticationPrincipal` em contexto de aplicação;
- convertem resultados em DTOs `Reply`;
- propagam erros de domínio/aplicação conforme o padrão HTTP existente.

### Contratos explícitos de estado e erro

- O backend deve retornar estados de negócio em campos explícitos dos DTOs ou
  códigos de erro estáveis, nunca exigir que o frontend deduza a regra a
  partir de um status HTTP genérico.
- A autorização deve consultar `accounts.status`; não existe estado de
  autorização independente em `tenants`.
- `401` representa falha de autenticação ou sessão; `403` representa falta de
  autorização. A account inativa não autoriza recursos protegidos.
- Toda mudança de contrato deve atualizar `specs/**/contracts` e manter os
  testes de integração alinhados.

Rotas versionadas usam `/v1`. Requisições de negócio aceitam:

```http
Authorization: Bearer <accessToken>
correlationId: <uuid>
flowId: <string>
channelId: <web|mobile|portal|integration>
```

O endpoint do painel do porteiro é:

```http
GET /v1/concierge/dashboard
```

Ele retorna o perfil autenticado, visitas ativas agendadas e encomendas do
tenant. A tela não deve implementar filtros de segurança; ela apenas apresenta
o resultado autorizado pela API. A autorização é realizada por
`ConciergeDashboardQueryHandlerImpl` antes das consultas aos output ports.

## Persistência

- Models de domínio não são entities JPA.
- Repositories Spring Data ficam somente em `adapters/outbound/postgres`.
- Output ports devem expressar intenção de negócio, não detalhes de SQL.
- Projeções são preferíveis quando uma query não precisa hidratar a entidade.
- Filtros de tenant devem fazer parte do método do output port/repository.
- Tokens de convite são armazenados somente como hash.
- Migrations versionadas são obrigatórias para produção.

## Checklist de implementação

Antes de abrir uma alteração:

- [ ] A operação foi classificada como command ou query.
- [ ] Existe input port adequado.
- [ ] O controller não chama repository.
- [ ] O use case chama somente output ports.
- [ ] Models de domínio estão livres de Spring/JPA/HTTP.
- [ ] Tenant e papel foram validados no backend.
- [ ] DTOs HTTP não vazam entities JPA.
- [ ] Queries compostas possuem handler próprio.
- [ ] O contrato HTTP foi atualizado em `specs/**/contracts`.
- [ ] `./gradlew :app:compileKotlin` passa.
- [ ] `./gradlew test` passa.

## Anti-padrões

Não fazer:

```text
Controller -> Repository
Controller -> Entity JPA
UseCase -> HttpServletRequest
UseCase -> ResponseEntity
Query -> Command somente para reutilizar leitura
Frontend -> autorização como única proteção
```

Quando uma implementação existente violar uma regra, corrigir o fluxo na
camada apropriada em vez de duplicar a chamada ou criar um atalho no controller.
