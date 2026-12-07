# Associação efetiva tenant–usuário

## Objetivo

Consolidar a cadeia de ownership `user -> person -> tenant -> account.status`,
sem duplicar escopo de negócio no registro de login.

## Regras

- `accounts` concentra status, plano e cobrança; `tenants` concentra os dados
  cadastrais do condomínio e referencia uma account por `account_id`.
- `persons` concentra dados cadastrais e referencia o condomínio por `tenant_id`.
- `users` contém somente identidade de login e `person_id`; não armazena
  `tenant_id` nem `account_id`.
- Tabelas funcionais permanecem tenant-scoped por `tenant_id`.
- Status operacional é sempre resolvido por `user -> person -> tenant -> account`.
- A migration deve copiar os vínculos existentes, validar toda inconsistência e
  falhar explicitamente antes de remover colunas duplicadas.

## Critérios de aceite

- Flyway preserva dados coerentes e interrompe a aplicação com erro explícito
  para vínculos órfãos, divergentes ou nomes de pessoa inconsistentes.
- Entidades, models, repositories e handlers não persistem escopo duplicado em
  `users` nem `account_id` nas tabelas funcionais.
- Login, refresh e autorização continuam derivando `account.status` pela cadeia
  efetiva.
- Documentação e diagrama ER refletem o schema final.
