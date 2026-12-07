DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'visitor_invitations'
          AND column_name = 'person_id'
    ) THEN
        ALTER TABLE visitor_invitations
            ADD COLUMN person_id VARCHAR(255);

        IF EXISTS (SELECT 1 FROM visitor_invitations) THEN
            RAISE EXCEPTION
                'visitor_invitations existentes precisam de um person_id antes da migração';
        END IF;
    END IF;
END
$$;

ALTER TABLE visitor_invitations
    ALTER COLUMN person_id SET NOT NULL;
