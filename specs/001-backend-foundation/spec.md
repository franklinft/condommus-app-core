# Fundação do backend Condommus App Core

## Objetivo

Implementar a base de backend necessária para atender os fluxos observados no
frontend: autenticação, contexto multi-tenant, cadastro de tenants,
moradores, convites de visitantes, validação de QR Code e encomendas.

## Escopo

### Incluído

- Arquitetura hexagonal em Kotlin e Spring Boot.
- PostgreSQL local.
- Models de domínio independentes de JPA.
- Ports de entrada e saída.
- Adapters REST e PostgreSQL.
- Autenticação por token e refresh token.
- Banco e schema compartilhados, com isolamento por `tenantId`.
- Administradores globais armazenados em tabela exclusiva, fora de `users`.
- Contratos HTTP versionados em `/v1`.

### Não incluído nesta primeira etapa

- Integração real com WhatsApp.
- Integração oficial com transportadoras.
- Armazenamento definitivo de imagens.
- Seleção de múltiplos tenants na interface.
- Fluxo completo de retirada de encomenda.

## Histórias de usuário

- Como administrador, quero cadastrar um tenant para iniciar um condomínio.
- Como usuário, quero autenticar e receber um contexto autorizado.
- Como morador, quero consultar moradores e autorizar chegadas.
- Como porteiro, quero criar e validar convites.
- Como porteiro, quero registrar encomendas associadas a um morador.
- Como porteiro, quero visualizar em um painel meu perfil, visitas agendadas e
  encomendas do condomínio.

## Regras de negócio

- Toda operação protegida deve validar o bearer token no backend.
- Usuários operacionais são autorizados por `scope`, `personId`, `tenantId` e
  `accountId`, todos derivados da cadeia persistida.
- Somente contas ativas podem operar.
- Usuários vinculados a accounts inativas não são autorizados a operar
  recursos protegidos; login e refresh devem respeitar essa regra.
- O perfil informa `accountStatus`, derivado da account. Nenhuma decisão de
  autorização consulta `tenant.status` ou `tenant.active`.
- Dados de um tenant não podem ser consultados por outro tenant.
- O administrador global é uma identidade de plataforma e não possui
  `tenantId`; sua representação persistida é exclusiva da tabela
  `global_admins`.
- Usuários de `users` sempre possuem `person_id`; a pessoa possui o
  `tenant_id` e não pode usar o papel reservado de administrador global.
- A autorização do administrador global exige `scope=ADMIN`; a autorização
  operacional exige `accountId` e `personId` coerentes com o usuário persistido
  e `accounts.status = ACTIVE`.
- Todo tenant possui exatamente uma account; somente a account possui status de
  negócio.
- Todo usuário operacional possui uma pessoa obrigatória do mesmo tenant.
- O JWT do administrador global contém `scope=ADMIN` e não contém `tenantId`.
- O JWT de usuário operacional contém `scope`, `accountId`, `personId` e
  `tenantId`, sem emitir `tenantActive`.
- Papéis tenant-scoped mantêm permissões granulares e não podem listar ou criar
  tenants globalmente.
- As chaves de permissões ficam centralizadas em `core/constants/Constants.kt`
  com o padrão `KEY_*`, como `KEY_VISITOR_READ = "visitor:read"`, e devem ser
  usadas por imports diretos do membro, sem referências qualificadas
  `Constants.KEY_*` no corpo das classes.
- A derivação por papel aceita o conjunto de permissões habilitadas pelos
  toggles de feature; uma permissão desabilitada não é concedida. As chaves de
  encomendas são `KEY_PACKAGE_READ` e `KEY_PACKAGE_WRITE`.
- Convite `preauthorized` pode ser validado uma vez.
- Convite `arrival` aguarda autorização do morador.
- Convite expirado, revogado, negado ou validado não pode ser reutilizado.
- Uma encomenda deve ser vinculada a um morador do tenant quando `residentId`
  for informado.
- O painel do porteiro deve retornar somente visitas ativas e encomendas do
  tenant do usuário autenticado.
- O administrador global pode consultar o painel de visitas de um tenant
  informado pelo header `tenantId`; usuários tenant-scoped continuam limitados
  ao `tenantId` presente no JWT.

## Critérios de aceite

- [ ] O projeto inicia com PostgreSQL local.
- [x] `POST /v1/tenants` cria um tenant no catálogo compartilhado.
- [x] `GET /v1/tenants` lista todos os tenants para o administrador global com
  `ALL` e rejeita identidades tenant-scoped.
- [x] `POST /v1/tenants` cria tenants para o administrador global com `ALL` e
  rejeita identidades tenant-scoped.
- [x] `GET /v1/visitor-invitations` aceita `tenantId` no header para
  administradores globais e preserva o isolamento dos usuários tenant-scoped.
- [x] Login retorna token e contexto de identidade.
- [x] O perfil de administrador global retorna `ALL`, enquanto usuários
  tenant-scoped mantêm permissões granulares.
- [ ] A derivação de permissões filtra as permissões do papel pelo conjunto de
  features habilitadas, mantendo `ALL` para o administrador global.
- [x] Login e bootstrap de administrador global usando `global_admins`.
- [x] Token inválido, account incoerente ou account inativa não acessa recursos
  protegidos.
- [ ] Repositories filtram dados por tenant.
- [ ] Convites possuem transições de estado válidas.
- [ ] Moradores e encomendas podem ser persistidos.
- [ ] O build Gradle passa.

## Impacto técnico

- Stack: Kotlin, Spring Boot, Spring Security, Spring Data JPA e PostgreSQL.
- Arquitetura: domínio, ports, use cases e adapters.
- Persistência: entities JPA isoladas por adapters, em tabelas compartilhadas.
- Configuração local: `application-local.yml`.

## Fontes

- Especificação de referência do frontend:
  `../004-backend-reference/spec.md`.
- Código mockado do frontend:
  `app/mock/index.mjs`.
