# Quickstart

1. Suba PostgreSQL local com `./devtools/start-local.sh`.
2. Inicie o backend com `./gradlew :app:bootRun`.
3. Confirme que Flyway aplica `V11__restore_tenant_user_association.sql`.
4. Verifique que o login emite contexto derivado por pessoa e que endpoints
   funcionais filtram por `tenant_id`.
5. Execute `./gradlew :app:test --no-daemon`.
