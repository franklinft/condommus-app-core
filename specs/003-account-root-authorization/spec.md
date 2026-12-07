# Autorização operacional pela raiz account (versão anterior)

> O contrato vigente de autenticação está em
> [`../005-account-scope-auth/spec.md`](../005-account-scope-auth/spec.md).
> Esta especificação registra a transição anterior e não deve ser usada para
> definir claims JWT novos.

## Objetivo

Garantir que toda autenticação e autorização operacional use a `account` como
raiz de negócio. O `tenant` fornece apenas o contexto resolvido pela relação
`tenants.account_id`; o estado de operação vem exclusivamente de
`accounts.status`.

## Escopo

- Validar os claims `accountId` e `personId` de tokens de usuários
  operacionais.
- Resolver a account diretamente pelo `accountId` do token.
- Permitir operação protegida somente quando `accounts.status = ACTIVE`.
- Remover decisões de autorização baseadas em `tenant.status` ou
  `tenant.active`, que não existem mais.
- Garantir que usuários operacionais tenham `tenant_id` e `account_id`
  obrigatórios e coerentes.
- Preservar o administrador global com `scope=ADMIN`, sem tenant ou account.

## Regras

1. Tokens operacionais devem conter `accountId` e `personId`; claims ausentes,
   inválidos ou inconsistentes rejeitam a autenticação.
2. A account autorizada é a account cujo id está no token e no usuário
   persistido. `tenantId` não participa da autorização.
3. Uma account diferente de `ACTIVE` não autoriza recursos protegidos.
4. O estado da account é lido de `accounts.status`; nenhuma validação consulta
   estado no tenant.
5. Usuários persistidos devem possuir `person_id`; a pessoa deve referenciar
   o tenant do usuário.
6. O login e o refresh rejeitam usuários de account inativa; recursos
   protegidos continuam bloqueados pelo filtro JWT.
7. Administradores globais são validados por `scope=ADMIN` e pela tabela
   `global_admins`, sem exigir `tenantId` ou `accountId`.

## Critérios de aceite

- [ ] Token operacional com account inexistente, ausente ou pertencente a outro
  tenant retorna `401` em recurso protegido.
- [ ] Token operacional de account inativa não acessa recurso protegido.
- [ ] Token operacional de account ativa e pertencente ao tenant acessa o
  recurso quando o usuário também está ativo.
- [ ] Login e refresh não emitem token operacional sem usuário, tenant ou
  account coerentes.
- [ ] Criação de usuário reutiliza a única account vinculada ao tenant; não
  cria account paralela nem reativa account inativa.
- [ ] O banco rejeita usuário com `(tenant_id, account_id)` incoerente.
- [ ] Administrador global continua autorizado sem contexto tenant.
- [ ] Não há validação de `tenant.status` ou `tenant.active`.

## Erros

- Token inválido, claims ausentes ou contexto inconsistente: `401 Unauthorized`.
- Account inativa: `401 Unauthorized` para recursos protegidos.
- Usuário sem associação tenant/account válida no login ou refresh: credenciais
  inválidas ou refresh inválido.
