ALTER TABLE refresh_tokens
    ADD COLUMN IF NOT EXISTS identity_type VARCHAR(32);

UPDATE refresh_tokens
SET identity_type = 'TENANT_USER'
WHERE identity_type IS NULL;

ALTER TABLE refresh_tokens
    ALTER COLUMN identity_type SET NOT NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM users
        WHERE account_id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Usuários sem account_id detectados: não é possível preservar o isolamento tenant-scoped';
    END IF;
END
$$;

ALTER TABLE users
    ALTER COLUMN account_id SET NOT NULL;
