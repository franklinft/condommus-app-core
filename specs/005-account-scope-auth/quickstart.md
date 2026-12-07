# Verificação rápida

1. Execute `./gradlew :app:test`.
2. Execute `./gradlew :app:build`.
3. Faça login com usuário operacional e decodifique o access token: confirme
   `scope`, `accountId`, `tenantId` e `personId`, derivados da cadeia efetiva.
4. Faça login com administrador global: confirme `scope=ADMIN` sem account,
   person ou tenant.
5. Altere `accounts.status` para `INACTIVE` e confirme `401` em recurso
   protegido.
