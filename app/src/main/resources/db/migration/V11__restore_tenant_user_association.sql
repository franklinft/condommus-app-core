-- Reestablish the approved ownership chain:
-- user -> person -> tenant -> account.status.
-- Every copy is validated before the legacy duplicate columns are removed.

ALTER TABLE persons ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM persons p
        LEFT JOIN tenants t ON t.account_id = p.account_id
        WHERE t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Persons sem tenant correspondente à account; migração interrompida';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM persons p
        WHERE p.tenant_id IS NOT NULL
          AND NOT EXISTS (
              SELECT 1
              FROM tenants t
              WHERE t.id = p.tenant_id
                AND t.account_id = p.account_id
          )
    ) THEN
        RAISE EXCEPTION
            'Persons com tenant_id/account_id incoerentes; resolução manual necessária';
    END IF;

    UPDATE persons p
    SET tenant_id = t.id
    FROM tenants t
    WHERE t.account_id = p.account_id
      AND p.tenant_id IS NULL;

    IF EXISTS (SELECT 1 FROM persons WHERE tenant_id IS NULL) THEN
        RAISE EXCEPTION 'Não foi possível preservar o tenant das persons';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM users u
        LEFT JOIN persons p ON p.id = u.person_id
        WHERE p.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Users sem person correspondente; migração interrompida';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM users u
        JOIN persons p ON p.id = u.person_id
        JOIN tenants t ON t.id = p.tenant_id
        WHERE u.account_id IS DISTINCT FROM t.account_id
           OR u.tenant_id IS DISTINCT FROM t.id
    ) THEN
        RAISE EXCEPTION
            'Users com person/tenant/account incoerentes; resolução manual necessária';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM users u
        JOIN persons p ON p.id = u.person_id
        WHERE u.name IS DISTINCT FROM p.name
    ) THEN
        RAISE EXCEPTION
            'Nome da person diverge do nome legado do user; resolução manual necessária';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM residents r
        LEFT JOIN tenants t ON t.account_id = r.account_id
        WHERE t.id IS NULL
    ) OR EXISTS (
        SELECT 1
        FROM packages p
        LEFT JOIN tenants t ON t.account_id = p.account_id
        WHERE t.id IS NULL
    ) OR EXISTS (
        SELECT 1
        FROM visitor_invitations i
        LEFT JOIN tenants t ON t.account_id = i.account_id
        WHERE t.id IS NULL
    ) OR EXISTS (
        SELECT 1
        FROM visitor_visits v
        LEFT JOIN tenants t ON t.account_id = v.account_id
        WHERE t.id IS NULL
    ) THEN
        RAISE EXCEPTION
            'Registros funcionais sem tenant correspondente; migração interrompida';
    END IF;
END
$$;

ALTER TABLE residents ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);
ALTER TABLE packages ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);
ALTER TABLE visitor_invitations ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);
ALTER TABLE visitor_visits ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);

UPDATE residents r
SET tenant_id = t.id
FROM tenants t
WHERE t.account_id = r.account_id
  AND r.tenant_id IS NULL;
UPDATE packages p
SET tenant_id = t.id
FROM tenants t
WHERE t.account_id = p.account_id
  AND p.tenant_id IS NULL;
UPDATE visitor_invitations i
SET tenant_id = t.id
FROM tenants t
WHERE t.account_id = i.account_id
  AND i.tenant_id IS NULL;
UPDATE visitor_visits v
SET tenant_id = t.id
FROM tenants t
WHERE t.account_id = v.account_id
  AND v.tenant_id IS NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM residents
        WHERE tenant_id IS NULL
           OR tenant_id <> (
               SELECT t.id FROM tenants t WHERE t.account_id = residents.account_id
           )
    ) OR EXISTS (
        SELECT 1 FROM packages
        WHERE tenant_id IS NULL
           OR tenant_id <> (
               SELECT t.id FROM tenants t WHERE t.account_id = packages.account_id
           )
    ) OR EXISTS (
        SELECT 1 FROM visitor_invitations
        WHERE tenant_id IS NULL
           OR tenant_id <> (
               SELECT t.id FROM tenants t WHERE t.account_id = visitor_invitations.account_id
           )
    ) OR EXISTS (
        SELECT 1 FROM visitor_visits
        WHERE tenant_id IS NULL
           OR tenant_id <> (
               SELECT t.id FROM tenants t WHERE t.account_id = visitor_visits.account_id
           )
    ) THEN
        RAISE EXCEPTION
            'Registros funcionais com tenant_id incoerente; resolução manual necessária';
    END IF;
END
$$;

ALTER TABLE persons ALTER COLUMN tenant_id SET NOT NULL;
ALTER TABLE residents ALTER COLUMN tenant_id SET NOT NULL;
ALTER TABLE packages ALTER COLUMN tenant_id SET NOT NULL;
ALTER TABLE visitor_invitations ALTER COLUMN tenant_id SET NOT NULL;
ALTER TABLE visitor_visits ALTER COLUMN tenant_id SET NOT NULL;

ALTER TABLE persons DROP CONSTRAINT IF EXISTS fk_persons_account;
ALTER TABLE users DROP CONSTRAINT IF EXISTS fk_users_person;
ALTER TABLE visitor_invitations
    DROP CONSTRAINT IF EXISTS fk_invitations_person_account;
ALTER TABLE visitor_visits
    DROP CONSTRAINT IF EXISTS fk_visits_attended_person_account;
DROP INDEX IF EXISTS ux_persons_id_account_id;
ALTER TABLE persons DROP COLUMN account_id;
ALTER TABLE persons
    ADD CONSTRAINT fk_persons_tenant
    FOREIGN KEY (tenant_id) REFERENCES tenants(id);

ALTER TABLE users DROP CONSTRAINT IF EXISTS fk_users_person;
ALTER TABLE users DROP CONSTRAINT IF EXISTS fk_users_account;
ALTER TABLE users DROP CONSTRAINT IF EXISTS fk_users_tenant_account;
ALTER TABLE users DROP COLUMN tenant_id;
ALTER TABLE users DROP COLUMN account_id;
ALTER TABLE users DROP COLUMN name;
ALTER TABLE users DROP COLUMN account_status;
ALTER TABLE users
    ADD CONSTRAINT fk_users_person
    FOREIGN KEY (person_id) REFERENCES persons(id);

ALTER TABLE residents DROP CONSTRAINT IF EXISTS fk_residents_account;
ALTER TABLE packages DROP CONSTRAINT IF EXISTS fk_packages_account;
ALTER TABLE visitor_invitations DROP CONSTRAINT IF EXISTS fk_invitations_account;
ALTER TABLE visitor_visits DROP CONSTRAINT IF EXISTS fk_visits_account;
ALTER TABLE packages DROP CONSTRAINT IF EXISTS fk_packages_resident_account;
ALTER TABLE visitor_invitations DROP CONSTRAINT IF EXISTS fk_invitations_person_account;
ALTER TABLE visitor_invitations DROP CONSTRAINT IF EXISTS fk_invitations_resident_account;
ALTER TABLE visitor_visits DROP CONSTRAINT IF EXISTS fk_visits_invitation_account;
ALTER TABLE visitor_visits DROP CONSTRAINT IF EXISTS fk_visits_attended_person_account;

ALTER TABLE residents DROP COLUMN account_id;
ALTER TABLE packages DROP COLUMN account_id;
ALTER TABLE visitor_invitations DROP COLUMN account_id;
ALTER TABLE visitor_visits DROP COLUMN account_id;

ALTER TABLE residents
    ADD CONSTRAINT fk_residents_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id);
ALTER TABLE packages
    ADD CONSTRAINT fk_packages_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id);
ALTER TABLE visitor_invitations
    ADD CONSTRAINT fk_invitations_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id);
ALTER TABLE visitor_visits
    ADD CONSTRAINT fk_visits_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id);

CREATE INDEX IF NOT EXISTS ix_persons_tenant_id ON persons (tenant_id);
CREATE INDEX IF NOT EXISTS ix_residents_tenant_id ON residents (tenant_id);
CREATE INDEX IF NOT EXISTS ix_packages_tenant_received_at
    ON packages (tenant_id, received_at DESC);
CREATE INDEX IF NOT EXISTS ix_invitations_tenant_person
    ON visitor_invitations (tenant_id, person_id);
CREATE INDEX IF NOT EXISTS ix_invitations_tenant_expires_at
    ON visitor_invitations (tenant_id, expires_at);
CREATE INDEX IF NOT EXISTS ix_visits_tenant_arrived_at
    ON visitor_visits (tenant_id, arrived_at DESC);
CREATE INDEX IF NOT EXISTS ix_visits_tenant_status
    ON visitor_visits (tenant_id, status);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'users'
          AND column_name = 'person_id'
    ) OR EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'users'
          AND column_name IN ('tenant_id', 'account_id')
    ) THEN
        RAISE EXCEPTION
            'Modelo final inválido: users deve manter somente person_id como vínculo de escopo';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'persons'
          AND column_name = 'tenant_id'
    ) OR EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'persons'
          AND column_name = 'account_id'
    ) THEN
        RAISE EXCEPTION
            'Modelo final inválido: persons deve referenciar tenant_id';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM (VALUES
            ('residents'),
            ('packages'),
            ('visitor_invitations'),
            ('visitor_visits')
        ) AS functional(table_name)
        WHERE NOT EXISTS (
            SELECT 1
            FROM information_schema.columns c
            WHERE c.table_schema = current_schema()
              AND c.table_name = functional.table_name
              AND c.column_name = 'tenant_id'
        ) OR EXISTS (
            SELECT 1
            FROM information_schema.columns c
            WHERE c.table_schema = current_schema()
              AND c.table_name = functional.table_name
              AND c.column_name = 'account_id'
        )
    ) THEN
        RAISE EXCEPTION
            'Modelo final inválido: tabelas funcionais devem usar somente tenant_id como escopo';
    END IF;
END
$$;
