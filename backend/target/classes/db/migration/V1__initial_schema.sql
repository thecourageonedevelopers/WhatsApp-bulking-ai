-- Enable extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "vector";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ============================================================
-- TENANTS
-- ============================================================
CREATE TABLE tenants (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name        VARCHAR(255) NOT NULL,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    plan        VARCHAR(50) NOT NULL DEFAULT 'starter',
    status      VARCHAR(50) NOT NULL DEFAULT 'active',
    settings    JSONB DEFAULT '{}',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tenants_slug ON tenants(slug);
CREATE INDEX idx_tenants_status ON tenants(status);

-- ============================================================
-- ROLES & PERMISSIONS
-- ============================================================
CREATE TABLE roles (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id   UUID REFERENCES tenants(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    is_system   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_roles_tenant_name ON roles(tenant_id, name);

CREATE TABLE permissions (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name        VARCHAR(100) NOT NULL UNIQUE,
    resource    VARCHAR(100) NOT NULL,
    action      VARCHAR(50) NOT NULL,
    description TEXT
);

CREATE TABLE role_permissions (
    role_id       UUID REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- ============================================================
-- USERS
-- ============================================================
CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    role_id         UUID REFERENCES roles(id),
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    first_name      VARCHAR(100),
    last_name       VARCHAR(100),
    avatar_url      TEXT,
    status          VARCHAR(50) NOT NULL DEFAULT 'active',
    last_login_at   TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_users_tenant_email ON users(tenant_id, email);
CREATE INDEX idx_users_tenant_id ON users(tenant_id);
CREATE INDEX idx_users_status ON users(tenant_id, status);

-- ============================================================
-- WHATSAPP ACCOUNTS
-- ============================================================
CREATE TABLE whatsapp_accounts (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    phone_number_id     VARCHAR(100) NOT NULL,
    waba_id             VARCHAR(100) NOT NULL,
    phone_number        VARCHAR(30) NOT NULL,
    display_name        VARCHAR(255),
    access_token        TEXT NOT NULL,
    webhook_secret      VARCHAR(255),
    status              VARCHAR(50) NOT NULL DEFAULT 'active',
    verified_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_wa_accounts_phone_number_id ON whatsapp_accounts(phone_number_id);
CREATE INDEX idx_wa_accounts_tenant_id ON whatsapp_accounts(tenant_id);

-- ============================================================
-- CUSTOMERS
-- ============================================================
CREATE TABLE customers (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    whatsapp_id     VARCHAR(30),
    phone_number    VARCHAR(30),
    name            VARCHAR(255),
    email           VARCHAR(255),
    avatar_url      TEXT,
    locale          VARCHAR(10),
    tags            TEXT[],
    custom_fields   JSONB DEFAULT '{}',
    notes           TEXT,
    status          VARCHAR(50) NOT NULL DEFAULT 'active',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_customers_tenant_whatsapp ON customers(tenant_id, whatsapp_id) WHERE whatsapp_id IS NOT NULL;
CREATE INDEX idx_customers_tenant_id ON customers(tenant_id);
CREATE INDEX idx_customers_phone ON customers(tenant_id, phone_number);
CREATE INDEX idx_customers_name_trgm ON customers USING gin(name gin_trgm_ops);

-- ============================================================
-- CONVERSATIONS
-- ============================================================
CREATE TABLE conversations (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    customer_id         UUID NOT NULL REFERENCES customers(id),
    whatsapp_account_id UUID REFERENCES whatsapp_accounts(id),
    assigned_to         UUID REFERENCES users(id),
    ai_agent_id         UUID,
    status              VARCHAR(50) NOT NULL DEFAULT 'open',
    channel             VARCHAR(50) NOT NULL DEFAULT 'whatsapp',
    subject             VARCHAR(500),
    summary             TEXT,
    ai_mode             BOOLEAN NOT NULL DEFAULT TRUE,
    last_message_at     TIMESTAMPTZ,
    resolved_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_conversations_tenant_id ON conversations(tenant_id);
CREATE INDEX idx_conversations_customer_id ON conversations(customer_id);
CREATE INDEX idx_conversations_status ON conversations(tenant_id, status);
CREATE INDEX idx_conversations_assigned ON conversations(tenant_id, assigned_to);
CREATE INDEX idx_conversations_last_msg ON conversations(tenant_id, last_message_at DESC);

-- ============================================================
-- MESSAGES
-- ============================================================
CREATE TABLE messages (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    conversation_id     UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    whatsapp_message_id VARCHAR(255),
    sender_type         VARCHAR(20) NOT NULL,
    sender_id           UUID,
    content             TEXT,
    message_type        VARCHAR(50) NOT NULL DEFAULT 'text',
    media_url           TEXT,
    media_type          VARCHAR(100),
    status              VARCHAR(50) NOT NULL DEFAULT 'sent',
    metadata            JSONB DEFAULT '{}',
    sent_at             TIMESTAMPTZ,
    delivered_at        TIMESTAMPTZ,
    read_at             TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_messages_conversation_id ON messages(conversation_id, created_at DESC);
CREATE INDEX idx_messages_whatsapp_id ON messages(whatsapp_message_id) WHERE whatsapp_message_id IS NOT NULL;
CREATE INDEX idx_messages_tenant_id ON messages(tenant_id);
CREATE INDEX idx_messages_created_at ON messages(tenant_id, created_at DESC);

-- ============================================================
-- TICKETS
-- ============================================================
CREATE TABLE tickets (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    customer_id     UUID REFERENCES customers(id),
    conversation_id UUID REFERENCES conversations(id),
    assigned_to     UUID REFERENCES users(id),
    title           VARCHAR(500) NOT NULL,
    description     TEXT,
    priority        VARCHAR(50) NOT NULL DEFAULT 'medium',
    status          VARCHAR(50) NOT NULL DEFAULT 'open',
    tags            TEXT[],
    due_at          TIMESTAMPTZ,
    resolved_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tickets_tenant_id ON tickets(tenant_id);
CREATE INDEX idx_tickets_status ON tickets(tenant_id, status);
CREATE INDEX idx_tickets_assigned ON tickets(tenant_id, assigned_to);
CREATE INDEX idx_tickets_priority ON tickets(tenant_id, priority, status);
CREATE INDEX idx_tickets_customer ON tickets(customer_id);

CREATE TABLE ticket_comments (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id   UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    ticket_id   UUID NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    author_id   UUID NOT NULL REFERENCES users(id),
    content     TEXT NOT NULL,
    is_internal BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ticket_comments_ticket_id ON ticket_comments(ticket_id, created_at);

-- ============================================================
-- AI AGENTS
-- ============================================================
CREATE TABLE ai_agents (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    type            VARCHAR(50) NOT NULL,
    description     TEXT,
    system_prompt   TEXT,
    model           VARCHAR(100),
    temperature     DECIMAL(3,2) DEFAULT 0.7,
    max_tokens      INTEGER DEFAULT 2048,
    tools_enabled   TEXT[],
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    config          JSONB DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ai_agents_tenant_id ON ai_agents(tenant_id);
CREATE INDEX idx_ai_agents_type ON ai_agents(tenant_id, type);

CREATE TABLE prompts (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id   UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    agent_id    UUID REFERENCES ai_agents(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    content     TEXT NOT NULL,
    variables   JSONB DEFAULT '[]',
    version     INTEGER NOT NULL DEFAULT 1,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_prompts_agent_id ON prompts(agent_id);

-- ============================================================
-- KNOWLEDGE BASE
-- ============================================================
CREATE TABLE knowledge_documents (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    title           VARCHAR(500) NOT NULL,
    content         TEXT NOT NULL,
    content_type    VARCHAR(50) NOT NULL DEFAULT 'text',
    source_url      TEXT,
    file_name       VARCHAR(255),
    file_size       BIGINT,
    tags            TEXT[],
    status          VARCHAR(50) NOT NULL DEFAULT 'processing',
    chunk_count     INTEGER DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_knowledge_docs_tenant_id ON knowledge_documents(tenant_id);
CREATE INDEX idx_knowledge_docs_status ON knowledge_documents(tenant_id, status);

CREATE TABLE knowledge_chunks (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    document_id     UUID NOT NULL REFERENCES knowledge_documents(id) ON DELETE CASCADE,
    content         TEXT NOT NULL,
    chunk_index     INTEGER NOT NULL,
    embedding       vector(1536),
    metadata        JSONB DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_knowledge_chunks_document ON knowledge_chunks(document_id);
CREATE INDEX idx_knowledge_chunks_embedding ON knowledge_chunks USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);

-- ============================================================
-- LEAD RECORDS
-- ============================================================
CREATE TABLE lead_records (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    customer_id     UUID REFERENCES customers(id),
    conversation_id UUID REFERENCES conversations(id),
    name            VARCHAR(255),
    email           VARCHAR(255),
    phone           VARCHAR(30),
    company         VARCHAR(255),
    source          VARCHAR(100),
    status          VARCHAR(50) NOT NULL DEFAULT 'new',
    score           INTEGER DEFAULT 0,
    notes           TEXT,
    custom_fields   JSONB DEFAULT '{}',
    qualified_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_leads_tenant_id ON lead_records(tenant_id);
CREATE INDEX idx_leads_status ON lead_records(tenant_id, status);
CREATE INDEX idx_leads_customer ON lead_records(customer_id);

-- ============================================================
-- ANALYTICS EVENTS
-- ============================================================
CREATE TABLE analytics_events (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    event_type      VARCHAR(100) NOT NULL,
    entity_type     VARCHAR(100),
    entity_id       UUID,
    user_id         UUID REFERENCES users(id),
    customer_id     UUID REFERENCES customers(id),
    properties      JSONB DEFAULT '{}',
    occurred_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_analytics_tenant_type ON analytics_events(tenant_id, event_type);
CREATE INDEX idx_analytics_occurred_at ON analytics_events(tenant_id, occurred_at DESC);
CREATE INDEX idx_analytics_entity ON analytics_events(tenant_id, entity_type, entity_id);

-- ============================================================
-- AUDIT LOGS
-- ============================================================
CREATE TABLE audit_logs (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id   UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    user_id     UUID REFERENCES users(id),
    action      VARCHAR(100) NOT NULL,
    resource    VARCHAR(100) NOT NULL,
    resource_id UUID,
    old_values  JSONB,
    new_values  JSONB,
    ip_address  INET,
    user_agent  TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_tenant_id ON audit_logs(tenant_id, created_at DESC);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_resource ON audit_logs(tenant_id, resource, resource_id);

-- ============================================================
-- SEED DATA: System Permissions
-- ============================================================
INSERT INTO permissions (name, resource, action, description) VALUES
('conversations:read', 'conversations', 'read', 'View conversations'),
('conversations:write', 'conversations', 'write', 'Create/update conversations'),
('conversations:delete', 'conversations', 'delete', 'Delete conversations'),
('messages:read', 'messages', 'read', 'Read messages'),
('messages:send', 'messages', 'send', 'Send messages'),
('customers:read', 'customers', 'read', 'View customers'),
('customers:write', 'customers', 'write', 'Create/update customers'),
('customers:delete', 'customers', 'delete', 'Delete customers'),
('tickets:read', 'tickets', 'read', 'View tickets'),
('tickets:write', 'tickets', 'write', 'Create/update tickets'),
('tickets:delete', 'tickets', 'delete', 'Delete tickets'),
('ai_agents:read', 'ai_agents', 'read', 'View AI agents'),
('ai_agents:write', 'ai_agents', 'write', 'Configure AI agents'),
('knowledge:read', 'knowledge', 'read', 'View knowledge base'),
('knowledge:write', 'knowledge', 'write', 'Manage knowledge base'),
('analytics:read', 'analytics', 'read', 'View analytics'),
('users:read', 'users', 'read', 'View users'),
('users:write', 'users', 'write', 'Manage users'),
('settings:read', 'settings', 'read', 'View settings'),
('settings:write', 'settings', 'write', 'Manage settings');
