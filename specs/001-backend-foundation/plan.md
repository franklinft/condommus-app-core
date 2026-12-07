# Plano técnico

## Arquitetura

```text
REST Controller
    -> Command or Query Handler
        -> Input Port
            -> Domain / Output Port
                -> PostgreSQL Adapter / external adapter
```

O domínio não deve depender de Spring, JPA, HTTP ou PostgreSQL.

## Organização

```text
app/src/main/kotlin/br/com/condommus/app/core/
├── adapters
├── configs
├── domain
├── exceptions
└── usecases
```

## Estratégia

1. Definir models e enums no domínio.
2. Definir ports de entrada e saída.
3. Implementar entities e repositories JPA.
4. Implementar use cases sem expor entities.
5. Implementar controllers e DTOs.
6. Aplicar autenticação com contexto técnico de tenant e escopo funcional por
   `accountId`.
7. Criar migrations e seeds para o schema compartilhado.
8. Validar com PostgreSQL local e testes de integração.

### Raiz de negócio account

`accounts` é a raiz de negócio do condomínio. `tenants` permanece como
contexto técnico e possui exatamente uma `account_id` obrigatória, única e
referenciada por chave estrangeira. O status de negócio é lido e alterado
somente em `accounts.status`; os campos `tenants.status` e `tenants.active`
foram removidos. A migration de transição valida associações legadas antes de
alterar constraints e falha sem apagar ou escolher dados silenciosamente.

## CQRS incremental

O backend adotará CQRS no nível da aplicação, sem event sourcing, mensageria ou
bancos separados nesta fase. Comandos alteram estado; queries são somente
leitura e podem usar projeções ou DTOs específicos.

Repositories nunca são chamados diretamente por controllers ou pelo domínio.
Toda persistência passa por um input port implementado em `usecases`, que
depende apenas de output ports. Controllers são adapters HTTP e não orquestram
queries compostas.

Commands principais:

- criação de tenant, usuário, convite e encomenda;
- revogação e autorização de convite;
- validação de convite.

Queries principais:

- listagens de tenants, usuários, moradores, encomendas e convites;
- convites pendentes;
- consulta pública de convite.

O domínio de convites foi o primeiro migrado: `VisitorInvitationCommandHandler`
concentra mutações e `VisitorInvitationQueryHandler` concentra leituras. O
controller permanece responsável apenas pelo adapter HTTP e pelo mapeamento
dos dados de autenticação para os handlers.

O painel do porteiro reutiliza os endpoints de recursos existentes. A listagem
de convites retorna os convites do próprio usuário para moradores e todos os
convites do tenant para usuários `CONCIERGE` ou `ADMIN`; encomendas e perfil
seguem suas próprias rotas.

A consulta pública por token usa uma projeção de leitura com apenas `name`,
`visitorType`, `expiresAt` e `status`, evitando hidratar a entidade completa.

As validações agora registram uma `VisitorVisit` em transação PostgreSQL. O
registro usa `validationId` único e bloqueio pessimista do convite durante a
validação, evitando duplicidade em leituras concorrentes. O painel da portaria
consulta as visitas pelo tenant autenticado e o atendimento manual grava o
porteiro e o horário, sem depender de SQS nesta etapa.

Cada handler deve receber o contexto autenticado quando necessário e aplicar
o escopo por `accountId` e `personId` no port/query, sem confiar em IDs enviados
pelo cliente.

Para consultas de porteiro, o escopo é `accountId` e o papel deve ser
`CONCIERGE` ou `ADMIN`. A autorização ocorre no query use case, antes da
consulta aos output ports, mesmo que a interface esconda recursos de outros
perfis.

O administrador global é representado pela tabela `global_admins` e pela
permissão especial `ALL`, derivada no backend. Os endpoints de listagem e
criação de tenants validarão essa permissão global antes de consultar ou
alterar o catálogo; identidades tenant-scoped continuam usando permissões
granulares e escopo de tenant. A emissão dos claims e o bootstrap ficam para a
etapa seguinte.

Na primeira fase, o PostgreSQL continuará sendo usado para leitura e escrita.
O database e o schema são compartilhados entre accounts. O isolamento é feito
por `account_id` nos models, repositories e constraints; não são criados schemas
dinâmicos durante o cadastro de tenant.

Como a aplicação ainda está em desenvolvimento, a transição não recupera dados
do modelo anterior. O ambiente local deve ser recriado com o schema vazio antes
da primeira execução das migrations; um banco legado sem reset explícito deve
falhar para evitar associação incorreta de dados.
Não serão introduzidos event sourcing, Kafka, filas, bancos separados ou
consistência eventual. A separação ocorrerá gradualmente, preservando os
controllers como adapters HTTP e o domínio sem dependências de Spring, JPA
ou HTTP.

## Contratos e adapters HTTP

- Controllers dependem somente de ports de entrada (`*UseCase`).
- Repositories são acessados exclusivamente por implementações `*UseCaseImpl`.
- `Command` representa entrada do caso de uso.
- `Reply` representa resposta HTTP e fica em `adapters/inbound/dtos`.
- Resultados internos do caso de uso usam nomes de aplicação/domínio, como
  `VisitorValidationOutcome`, e nunca dependem de HTTP.
- O frontend mantém mocks disponíveis por padrão em desenvolvimento. A
  integração real é ativada com `NEXT_PUBLIC_USE_MOCKS=false`; isso permite
  desenvolver a interface sem depender do backend.

## Decisões

- Identificadores serão UUID no domínio, salvo compatibilidade legada.
- Tokens de convite serão armazenados como hash.
- O token JWT carregará apenas claims necessários e verificáveis.
- O backend é a única fonte de verdade para autenticação e autorização.
- Entidades funcionais pertencentes a uma account devem carregar `account_id`; o caso de uso
  não cria schemas nem tabelas.
- Administradores globais devem ser persistidos em `global_admins`, nunca em
  `users`; a próxima etapa deverá consultar o port
  `GlobalAdminRepository` para autenticação e bootstrap.
- A estrutura e as constraints do banco são responsabilidade de migrations
  versionadas, não do fluxo de criação de tenant.
- RLS poderá ser adicionada como defesa em profundidade após a migração dos
  repositories; ela não substitui a autorização no caso de uso.
- `ddl-auto: update` é aceitável somente no desenvolvimento; produção deve
  utilizar migrations versionadas.
- CQRS será incremental e aplicado no nível da aplicação.
