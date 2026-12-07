# Plano

1. Atualizar o contrato do port de JWT para claims por account/person.
2. Alterar emissão no login e refresh, preservando a validação de refresh
   persistido e o fluxo global.
3. Validar o contexto operacional no filtro por `tenantId + personId`, resolver
   `accountId` via `tenants.account_id` e validar `accounts.status`.
4. Atualizar o perfil autenticado e contratos HTTP com o tenant derivado.
5. Executar testes focados e build Gradle.


> Atualização: a associação efetiva vigente é documentada em [006-tenant-user-association](../006-tenant-user-association/), que substitui a duplicação de escopo em `users` e nas tabelas funcionais.
