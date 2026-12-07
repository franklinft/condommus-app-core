-- Transitional copy for V11. The final model is restored by V11 as
-- accounts -> tenants -> persons -> users, with users.person_id as the only
-- user-to-domain association and tenant_id on functional tables.
CREATE TABLE IF NOT EXISTS persons (
    id VARCHAR(255) PRIMARY KEY,
    account_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    CONSTRAINT fk_persons_account
        FOREIGN KEY (account_id) REFERENCES accounts(id)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_persons_id_account_id
    ON persons (id, account_id);

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS person_id VARCHAR(255);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM users
        WHERE person_id IS NOT NULL
          AND person_id <> id
    ) THEN
        RAISE EXCEPTION
            'Users com person_id diferente do identificador legado; resolução manual necessária';
    END IF;

    INSERT INTO persons (id, account_id, name)
    SELECT u.id, u.account_id, u.name
    FROM users u
    ON CONFLICT (id) DO UPDATE
        SET account_id = EXCLUDED.account_id,
            name = EXCLUDED.name
        WHERE persons.account_id = EXCLUDED.account_id;

    IF EXISTS (
        SELECT 1
        FROM users u
        JOIN persons p ON p.id = u.id
        WHERE p.account_id <> u.account_id
    ) THEN
        RAISE EXCEPTION
            'Users e persons com account_id divergente; resolução manual necessária';
    END IF;

    UPDATE users SET person_id = id WHERE person_id IS NULL;

    IF EXISTS (SELECT 1 FROM users WHERE person_id IS NULL) THEN
        RAISE EXCEPTION 'Não foi possível preservar person_id dos usuários';
    END IF;
END
$$;

ALTER TABLE users
    ALTER COLUMN person_id SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS ux_users_person_id
    ON users (person_id);

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS fk_users_person;

ALTER TABLE users
    ADD CONSTRAINT fk_users_person
    FOREIGN KEY (person_id, account_id)
    REFERENCES persons (id, account_id);

ALTER TABLE residents ADD COLUMN IF NOT EXISTS account_id BIGINT;
ALTER TABLE packages ADD COLUMN IF NOT EXISTS account_id BIGINT;
ALTER TABLE visitor_invitations ADD COLUMN IF NOT EXISTS account_id BIGINT;
ALTER TABLE visitor_visits ADD COLUMN IF NOT EXISTS account_id BIGINT;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM residents r
        LEFT JOIN tenants t
          ON t.id = r.tenant_id
         AND t.account_id = r.account_id
        WHERE r.account_id IS NOT NULL
          AND t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Residents com account_id incoerente com o tenant foram detectados';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM packages p
        LEFT JOIN tenants t
          ON t.id = p.tenant_id
         AND t.account_id = p.account_id
        WHERE p.account_id IS NOT NULL
          AND t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Packages com account_id incoerente com o tenant foram detectados';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM visitor_invitations i
        LEFT JOIN tenants t
          ON t.id = i.tenant_id
         AND t.account_id = i.account_id
        WHERE i.account_id IS NOT NULL
          AND t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Visitor invitations com account_id incoerente com o tenant foram detectados';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM visitor_visits v
        LEFT JOIN tenants t
          ON t.id = v.tenant_id
         AND t.account_id = v.account_id
        WHERE v.account_id IS NOT NULL
          AND t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Visitor visits com account_id incoerente com o tenant foram detectados';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM residents r
        LEFT JOIN tenants t ON t.id = r.tenant_id
        WHERE r.account_id IS NULL AND t.account_id IS NULL
    ) THEN
        RAISE EXCEPTION 'Residents sem tenant/account correspondente';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM packages p
        LEFT JOIN tenants t ON t.id = p.tenant_id
        WHERE p.account_id IS NULL AND t.account_id IS NULL
    ) THEN
        RAISE EXCEPTION 'Packages sem tenant/account correspondente';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM visitor_invitations i
        LEFT JOIN tenants t ON t.id = i.tenant_id
        WHERE i.account_id IS NULL AND t.account_id IS NULL
    ) THEN
        RAISE EXCEPTION 'Visitor invitations sem tenant/account correspondente';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM visitor_visits v
        LEFT JOIN tenants t ON t.id = v.tenant_id
        WHERE v.account_id IS NULL AND t.account_id IS NULL
    ) THEN
        RAISE EXCEPTION 'Visitor visits sem tenant/account correspondente';
    END IF;

    UPDATE residents r SET account_id = t.account_id
    FROM tenants t WHERE r.account_id IS NULL AND t.id = r.tenant_id;
    UPDATE packages p SET account_id = t.account_id
    FROM tenants t WHERE p.account_id IS NULL AND t.id = p.tenant_id;
    UPDATE visitor_invitations i SET account_id = t.account_id
    FROM tenants t WHERE i.account_id IS NULL AND t.id = i.tenant_id;
    UPDATE visitor_visits v SET account_id = t.account_id
    FROM tenants t WHERE v.account_id IS NULL AND t.id = v.tenant_id;

    IF EXISTS (
        SELECT 1 FROM residents WHERE account_id IS NULL
        UNION ALL SELECT 1 FROM packages WHERE account_id IS NULL
        UNION ALL SELECT 1 FROM visitor_invitations WHERE account_id IS NULL
        UNION ALL SELECT 1 FROM visitor_visits WHERE account_id IS NULL
    ) THEN
        RAISE EXCEPTION 'Registros funcionais sem account_id após migração';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM packages p
        LEFT JOIN residents r
          ON r.id = p.resident_id
         AND r.account_id = p.account_id
        WHERE p.resident_id IS NOT NULL
          AND r.id IS NULL
    ) THEN
        RAISE EXCEPTION
        'Packages com resident_id órfão ou de outra account';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM visitor_invitations i
        LEFT JOIN persons p
          ON p.id = i.person_id
         AND p.account_id = i.account_id
        WHERE p.id IS NULL
    ) THEN
        RAISE EXCEPTION
        'Visitor invitations com person_id órfão ou de outra account';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM visitor_invitations i
        LEFT JOIN residents r
          ON r.id = i.resident_id
         AND r.account_id = i.account_id
        WHERE i.resident_id IS NOT NULL
          AND r.id IS NULL
    ) THEN
        RAISE EXCEPTION
        'Visitor invitations com resident_id órfão ou de outra account';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM visitor_visits v
        LEFT JOIN visitor_invitations i
          ON i.id = v.invitation_id
         AND i.account_id = v.account_id
        WHERE i.id IS NULL
    ) THEN
        RAISE EXCEPTION
        'Visitor visits com invitation_id órfão ou de outra account';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM visitor_visits v
        LEFT JOIN persons p
          ON p.id = v.attended_by_person_id
         AND p.account_id = v.account_id
        WHERE v.attended_by_person_id IS NOT NULL
          AND p.id IS NULL
    ) THEN
        RAISE EXCEPTION
        'Visitor visits com attended_by_person_id órfão ou de outra account';
    END IF;
END
$$;

ALTER TABLE residents ALTER COLUMN account_id SET NOT NULL;
ALTER TABLE packages ALTER COLUMN account_id SET NOT NULL;
ALTER TABLE visitor_invitations ALTER COLUMN account_id SET NOT NULL;
ALTER TABLE visitor_visits ALTER COLUMN account_id SET NOT NULL;

ALTER TABLE residents
    ADD CONSTRAINT fk_residents_account FOREIGN KEY (account_id) REFERENCES accounts(id);
ALTER TABLE packages
    ADD CONSTRAINT fk_packages_account FOREIGN KEY (account_id) REFERENCES accounts(id);
ALTER TABLE visitor_invitations
    ADD CONSTRAINT fk_invitations_account FOREIGN KEY (account_id) REFERENCES accounts(id);
ALTER TABLE visitor_visits
    ADD CONSTRAINT fk_visits_account FOREIGN KEY (account_id) REFERENCES accounts(id);

CREATE UNIQUE INDEX IF NOT EXISTS ux_residents_id_account_id
    ON residents (id, account_id);
CREATE UNIQUE INDEX IF NOT EXISTS ux_invitations_id_account_id
    ON visitor_invitations (id, account_id);

ALTER TABLE packages
    ADD CONSTRAINT fk_packages_resident_account
    FOREIGN KEY (resident_id, account_id)
    REFERENCES residents (id, account_id);

ALTER TABLE visitor_invitations
    ADD CONSTRAINT fk_invitations_person_account
    FOREIGN KEY (person_id, account_id)
    REFERENCES persons (id, account_id);

ALTER TABLE visitor_invitations
    ADD CONSTRAINT fk_invitations_resident_account
    FOREIGN KEY (resident_id, account_id)
    REFERENCES residents (id, account_id);

ALTER TABLE visitor_visits
    ADD CONSTRAINT fk_visits_invitation_account
    FOREIGN KEY (invitation_id, account_id)
    REFERENCES visitor_invitations (id, account_id);

ALTER TABLE visitor_visits
    ADD CONSTRAINT fk_visits_attended_person_account
    FOREIGN KEY (attended_by_person_id, account_id)
    REFERENCES persons (id, account_id);

CREATE INDEX IF NOT EXISTS ix_residents_account_id ON residents (account_id);
CREATE INDEX IF NOT EXISTS ix_packages_account_received_at
    ON packages (account_id, received_at DESC);
CREATE INDEX IF NOT EXISTS ix_invitations_account_person
    ON visitor_invitations (account_id, person_id);
CREATE INDEX IF NOT EXISTS ix_invitations_account_expires_at
    ON visitor_invitations (account_id, expires_at);
CREATE INDEX IF NOT EXISTS ix_visits_account_arrived_at
    ON visitor_visits (account_id, arrived_at DESC);
CREATE INDEX IF NOT EXISTS ix_visits_account_status
    ON visitor_visits (account_id, status);

ALTER TABLE residents DROP COLUMN tenant_id;
ALTER TABLE packages DROP COLUMN tenant_id;
ALTER TABLE visitor_invitations DROP COLUMN tenant_id;
ALTER TABLE visitor_visits DROP COLUMN tenant_id;
