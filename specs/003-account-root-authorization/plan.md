# Plano de implementação

1. Ajustar o contrato e a documentação para declarar `accounts.status` como
   única fonte de autorização operacional.
2. Validar o contexto account/person no login, refresh e filtro JWT.
3. Remover checagens de estado derivadas do tenant; o contrato final de claims
   está em `005-account-scope-auth`.
4. Reforçar a coerência de usuários na aplicação e no PostgreSQL com FK
   composta.
5. Executar testes focados e build Gradle.
