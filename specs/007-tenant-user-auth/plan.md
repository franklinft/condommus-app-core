# Plano

1. Atualizar o contrato de claims e perfil para incluir `tenantId`.
2. Emitir `tenantId` e `accountId` derivado no JWT operacional.
3. Resolver login e refresh pela cadeia tenant/account e exigir account ativa.
4. Validar o mesmo contexto no filtro JWT e no perfil autenticado.
5. Atualizar testes e documentação e executar testes focados e build.
