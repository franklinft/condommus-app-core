# Plano

1. Criar migration Flyway de cópia validada de `account_id` para `tenant_id` em
   persons e tabelas funcionais.
2. Validar person/user e functional records antes de remover duplicidades.
3. Simplificar entidades de login para `person_id` e resolver contexto por joins
   de repositories.
4. Migrar repositories, use cases e handlers funcionais para `tenant_id`.
5. Atualizar contratos e documentação e executar testes focados, compilação e
   `git diff --check`.
