# Verificação rápida

1. Subir PostgreSQL local e aplicar as migrations:
   `./gradlew :app:flywayMigrate` (ou iniciar a aplicação local).
2. Confirmar que `tenants.account_id` é `NOT NULL` e único.
3. Criar um tenant (que provisiona sua única account) e um usuário associado
   ao tenant dono da account; a criação do usuário não cria outra account.
4. Autenticar e chamar um endpoint protegido com o token emitido.
5. Alterar `accounts.status` para `INACTIVE` e confirmar `401` no endpoint
   protegido.
6. Gerar token com `accountId` de outro tenant e confirmar `401`.
7. Autenticar o administrador global sem `tenantId`/`accountId` e confirmar
   acesso às operações globais.
