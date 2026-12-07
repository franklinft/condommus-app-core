ALTER TABLE accounts
    ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM accounts
        WHERE tenant_id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Banco legado detectado: recrie o database antes de aplicar o schema compartilhado';
    END IF;
END
$$;

ALTER TABLE accounts
    ALTER COLUMN tenant_id SET NOT NULL;

CREATE INDEX IF NOT EXISTS ix_accounts_tenant_id
    ON accounts (tenant_id);

CREATE INDEX IF NOT EXISTS ix_users_tenant_id
    ON users (tenant_id);

CREATE INDEX IF NOT EXISTS ix_users_tenant_account
    ON users (tenant_id, account_id);

CREATE INDEX IF NOT EXISTS ix_residents_tenant_id
    ON residents (tenant_id);

CREATE INDEX IF NOT EXISTS ix_packages_tenant_received_at
    ON packages (tenant_id, received_at DESC);

CREATE INDEX IF NOT EXISTS ix_packages_tenant_resident
    ON packages (tenant_id, resident_id);

CREATE INDEX IF NOT EXISTS ix_invitations_tenant_person
    ON visitor_invitations (tenant_id, person_id);

CREATE INDEX IF NOT EXISTS ix_invitations_tenant_expires_at
    ON visitor_invitations (tenant_id, expires_at);

CREATE INDEX IF NOT EXISTS ix_visitor_visits_tenant_arrived_at
    ON visitor_visits (tenant_id, arrived_at DESC);

CREATE INDEX IF NOT EXISTS ix_visitor_visits_tenant_status
    ON visitor_visits (tenant_id, status);

ALTER TABLE tenants
    DROP COLUMN IF EXISTS schema_name;
