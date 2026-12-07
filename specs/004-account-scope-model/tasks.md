# Tarefas

- [x] Criar persons e preservar usuários existentes.
- [x] Migrar tabelas funcionais de tenant para account.
- [x] Adicionar FKs e índices de coerência por account.
- [x] Atualizar entities, models e repositories.
- [x] Atualizar contratos e documentação do modelo.
- [x] Executar compilação e testes focados (`./gradlew :app:test`).
- [x] Migrar o contrato JWT e a autorização operacional para account/person
  em `005-account-scope-auth`.


> Atualização: a associação efetiva vigente é documentada em [006-tenant-user-association](../006-tenant-user-association/), que substitui a duplicação de escopo em `users` e nas tabelas funcionais.
