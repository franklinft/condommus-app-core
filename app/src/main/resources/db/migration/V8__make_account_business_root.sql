ALTER TABLE tenants
    ADD COLUMN IF NOT EXISTS account_id BIGINT;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM accounts
        WHERE tenant_id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Accounts sem tenant_id detectadas; não é possível associar tenants sem perder dados';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM accounts
        GROUP BY tenant_id
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION
            'Mais de uma account encontrada para um tenant; resolução manual necessária';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM accounts a
        LEFT JOIN tenants t ON t.id = a.tenant_id
        WHERE t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Accounts sem tenant correspondente detectadas; resolução manual necessária';
    END IF;

    UPDATE tenants t
    SET account_id = a.id
    FROM accounts a
    WHERE a.tenant_id = t.id;

    IF EXISTS (
        SELECT 1
        FROM tenants
        WHERE account_id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Tenants sem account correspondente detectados; resolução manual necessária';
    END IF;
END
$$;

ALTER TABLE tenants
    ALTER COLUMN account_id SET NOT NULL;

ALTER TABLE tenants
    DROP CONSTRAINT IF EXISTS fk_tenants_account;

ALTER TABLE tenants
    ADD CONSTRAINT fk_tenants_account
    FOREIGN KEY (account_id) REFERENCES accounts(id);

CREATE UNIQUE INDEX IF NOT EXISTS ux_tenants_account_id
    ON tenants (account_id);

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS fk_users_account_tenant;

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS fk_users_account;

ALTER TABLE users
    ADD CONSTRAINT fk_users_account
    FOREIGN KEY (account_id) REFERENCES accounts(id);

DROP INDEX IF EXISTS ix_users_tenant_account;
DROP INDEX IF EXISTS ux_accounts_tenant_id_id;
DROP INDEX IF EXISTS ix_accounts_tenant_id;

ALTER TABLE accounts
    DROP COLUMN IF EXISTS tenant_id;

ALTER TABLE tenants
    DROP CONSTRAINT IF EXISTS ck_tenants_status;

ALTER TABLE tenants
    DROP COLUMN IF EXISTS status;

ALTER TABLE tenants
    DROP COLUMN IF EXISTS active;
