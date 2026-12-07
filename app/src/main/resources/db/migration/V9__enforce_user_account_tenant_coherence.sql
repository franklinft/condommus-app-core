DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM users u
        LEFT JOIN tenants t
            ON t.id = u.tenant_id
           AND t.account_id = u.account_id
        WHERE t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Usuários com account_id incoerente com o tenant foram detectados';
    END IF;
END
$$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_tenants_id_account_id
    ON tenants (id, account_id);

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS fk_users_tenant_account;

ALTER TABLE users
    ADD CONSTRAINT fk_users_tenant_account
    FOREIGN KEY (tenant_id, account_id)
    REFERENCES tenants (id, account_id);
