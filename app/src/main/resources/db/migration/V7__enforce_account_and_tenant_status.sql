ALTER TABLE tenants
    ADD COLUMN IF NOT EXISTS status VARCHAR(32);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'tenants'
          AND column_name = 'active'
    ) THEN
        EXECUTE $sql$
            UPDATE tenants
            SET status = CASE
                WHEN active THEN 'ACTIVE'
                ELSE 'INACTIVE'
            END
            WHERE status IS NULL
        $sql$;
    ELSE
        UPDATE tenants
        SET status = 'ACTIVE'
        WHERE status IS NULL;
    END IF;
END
$$;

ALTER TABLE tenants
    ALTER COLUMN status SET DEFAULT 'ACTIVE',
    ALTER COLUMN status SET NOT NULL;

ALTER TABLE tenants
    DROP CONSTRAINT IF EXISTS ck_tenants_status;

ALTER TABLE tenants
    ADD CONSTRAINT ck_tenants_status
    CHECK (status IN ('ACTIVE', 'INACTIVE'));

ALTER TABLE tenants
    DROP COLUMN IF EXISTS active;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM users
        WHERE account_id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Usuários sem account_id detectados; associe cada usuário a uma account antes da migration';
    END IF;
END
$$;

ALTER TABLE users
    ALTER COLUMN account_id SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS ux_accounts_tenant_id_id
    ON accounts (tenant_id, id);

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS fk_users_account_tenant;

ALTER TABLE users
    ADD CONSTRAINT fk_users_account_tenant
    FOREIGN KEY (tenant_id, account_id)
    REFERENCES accounts (tenant_id, id);
