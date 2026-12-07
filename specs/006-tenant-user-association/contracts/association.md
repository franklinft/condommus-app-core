# Contrato de associação

- Contexto operacional autenticado contém `personId` e `accountId` derivados da
  relação persistida, nunca de colunas duplicadas em `users`.
- Consultas e escritas funcionais recebem `tenantId` e filtram por ele.
- Account status é consultado em `accounts`; status inexistente ou diferente de
  `ACTIVE` não autoriza operações protegidas.
