CREATE TABLE IF NOT EXISTS global_admins (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    scope VARCHAR(32) NOT NULL DEFAULT 'ADMIN',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_global_admins_scope CHECK (scope = 'ADMIN')
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_global_admins_email
    ON global_admins (email);

DO $$
BEGIN
    INSERT INTO global_admins (id, name, email, password_hash, active, created_at)
    SELECT id, name, email, password_hash, active, COALESCE(created_at, CURRENT_TIMESTAMP)
    FROM users
    WHERE UPPER(role) = 'ADMIN'
    ON CONFLICT (id) DO NOTHING;

    DELETE FROM users
    WHERE UPPER(role) = 'ADMIN';

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_users_not_global_admin'
          AND conrelid = 'users'::regclass
    ) THEN
        ALTER TABLE users
            ADD CONSTRAINT ck_users_not_global_admin
            CHECK (UPPER(role) <> 'ADMIN');
    END IF;
END
$$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM users
        WHERE tenant_id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Usuários sem tenant_id detectados: não é possível preservar o isolamento tenant-scoped';
    END IF;
END
$$;

ALTER TABLE users
    ALTER COLUMN tenant_id SET NOT NULL;
