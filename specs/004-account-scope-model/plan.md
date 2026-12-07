# Plano

1. Criar migration Flyway de transição segura, com validações antes de cada
   remoção.
2. Adicionar entidade/model de pessoa e `users.person_id`.
3. Migrar entidades, models e repositories funcionais para `accountId`.
4. Atualizar contratos de dados e registrar que JWT permanece compatível até o
   próximo todo.
5. Executar compilação e testes focados.


> Atualização: a associação efetiva vigente é documentada em [006-tenant-user-association](../006-tenant-user-association/), que substitui a duplicação de escopo em `users` e nas tabelas funcionais.
