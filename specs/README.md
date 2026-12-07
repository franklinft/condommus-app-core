# Especificações

Esta pasta contém as especificações funcionais e técnicas do backend
Condommus App Core.

As regras operacionais de arquitetura, CQRS e dependências entre camadas estão
em [`../PLAYBOOK.md`](../PLAYBOOK.md). O playbook deve ser consultado antes de
criar controllers, use cases, queries ou adapters.

Cada funcionalidade deve possuir uma pasta numerada com:

```text
specs/
└── 001-backend-foundation/
    ├── spec.md
    ├── plan.md
    ├── tasks.md
    ├── quickstart.md
    ├── data-model.md
    └── contracts/
```

- `spec.md`: requisitos e comportamento esperado.
- `plan.md`: decisões arquiteturais e estratégia de implementação.
- `tasks.md`: tarefas executáveis e dependências.
- `quickstart.md`: cenários verificáveis localmente.
- `data-model.md`: entidades, relacionamentos e integridade.
- `contracts/`: contratos HTTP e integrações.

O modelo vigente de persistência e associação de identidade está em
[`006-tenant-user-association`](./006-tenant-user-association/). Ele mantém
`tenant_id` nas tabelas funcionais e usa a cadeia `user -> person -> tenant ->
account.status`, sem escopos duplicados em `users`.

O contrato de autenticação dessa cadeia está em
[`007-tenant-user-auth`](./007-tenant-user-auth/).
