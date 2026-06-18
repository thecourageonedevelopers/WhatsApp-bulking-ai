-- analytics_events: missing created_at and updated_at (entity extends TenantAwareEntity)
ALTER TABLE analytics_events
    ADD COLUMN IF NOT EXISTS created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ADD COLUMN IF NOT EXISTS updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW();

-- messages: missing updated_at (entity extends TenantAwareEntity)
ALTER TABLE messages
    ADD COLUMN IF NOT EXISTS updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW();

-- roles: missing updated_at (entity extends BaseEntity)
ALTER TABLE roles
    ADD COLUMN IF NOT EXISTS updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW();

