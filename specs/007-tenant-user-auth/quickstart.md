# Verificação rápida

1. Execute `./gradlew :app:test`.
2. Execute `./gradlew :app:build`.
3. Faça login operacional e confirme no access token `scope`, `personId`,
   `tenantId` e `accountId` derivado.
4. Faça login global e confirme `scope=ADMIN` sem tenant, account ou person.
5. Altere `accounts.status` para `INACTIVE` e confirme falha no login,
   refresh e acesso protegido.
