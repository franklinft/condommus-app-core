# Autenticação por escopo de account

## Objetivo

Emitir e validar tokens operacionais usando a cadeia
`user -> person -> tenant -> account` como escopo efetivo.

## Atores

- Usuário operacional associado a uma `person` e uma `account`.
- Administrador global persistido em `global_admins`.

## Regras

1. O access token operacional contém `scope`, `personId`, `tenantId` e
   `accountId`, todos derivados da cadeia persistida. Não contém
   `tenantActive`.
2. O access token do administrador global contém `scope=ADMIN` e não contém
   `accountId`, `personId` ou `tenantId`.
3. O filtro JWT operacional consulta o usuário por `personId`, resolve
   `tenantId` por `persons.tenant_id` e `accountId` por `tenants.account_id`,
   confirma o e-mail do sujeito e verifica o papel persistido.
4. O filtro consulta `accounts.status` pela account do tenant; somente `ACTIVE`
   autoriza recursos operacionais.
5. Login e refresh somente emitem tokens operacionais para usuários ativos com
   `personId`, tenant e account existentes coerentes.
6. Refresh global continua validando o registro em `global_admins`, sem
   contexto de account ou tenant.
7. O perfil expõe `scope`, `accountId`, `tenantId` e `personId` quando
   aplicáveis e deriva `accountStatus` da account atual.

## Critérios de aceite

- Token operacional novo possui `scope`, `accountId`, `tenantId` e `personId`.
- Token global possui `scope=ADMIN` sem account, person ou tenant.
- Token com account/person inexistentes, incoerentes, usuário inativo, papel
  divergente ou account diferente de `ACTIVE` retorna `401`.
- Login e refresh não emitem token operacional sem account/person coerentes.
- `/v1/auth/profile` retorna identidade, tenant e status da account derivados
  pela cadeia efetiva.
- O build e os testes focados passam.

## Erros

- JWT inválido, refresh inválido ou contexto operacional inconsistente:
  `401 Unauthorized`.
- Account não ativa: `401 Unauthorized` para recursos protegidos.
