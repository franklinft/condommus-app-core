# Tarefas

- [x] Definir claims operacionais e claims do administrador global.
- [x] Atualizar `JwtTokenUseCase` e `JwtTokenImpl`.
- [x] Atualizar login e refresh para resolver account por tenant.
- [x] Atualizar filtro JWT para consultar `tenantId + personId` e status da
  account derivada.
- [x] Atualizar perfil e DTO de autenticação com `tenantId` derivado.
- [x] Atualizar contratos e documentação.
- [x] Adicionar teste focado dos claims emitidos.
- [x] Executar testes focados e build.


> Atualização: a associação efetiva vigente é documentada em [006-tenant-user-association](../006-tenant-user-association/), que substitui a duplicação de escopo em `users` e nas tabelas funcionais.
