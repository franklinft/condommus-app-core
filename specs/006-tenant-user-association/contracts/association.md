# Contrato de associação

- Contexto operacional autenticado contém `personId` e `accountId` derivados da
  relação persistida, nunca de colunas duplicadas em `users`.
- Consultas e escritas funcionais recebem `tenantId` e filtram por ele.
- Account status é consultado em `accounts`; status inexistente ou diferente de
  `ACTIVE` não autoriza operações protegidas.
- `POST /v1/users` recebe o `Origin` do frontend tenant-scoped e resolve o
  `tenantId` pelo host cadastrado em `tenants`; o `tenantId` não é aceito no
  payload.
