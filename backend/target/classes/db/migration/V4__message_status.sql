CREATE TABLE message_status (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    whatsapp_message_id VARCHAR(255) NOT NULL,
    status              VARCHAR(50)  NOT NULL,
    recipient_id        VARCHAR(50),
    received_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_message_status_wamid ON message_status(whatsapp_message_id);
CREATE INDEX idx_message_status_status ON message_status(status);
