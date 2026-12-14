CREATE TABLE auth_sessions (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                               user_id UUID NOT NULL,

                               refresh_token_hash VARCHAR(64) NOT NULL,

                               created_at TIMESTAMPTZ NOT NULL
                                                   DEFAULT CURRENT_TIMESTAMP,

                               updated_at TIMESTAMPTZ NOT NULL
                                                   DEFAULT CURRENT_TIMESTAMP,

                               expires_at TIMESTAMPTZ NOT NULL,

                               CONSTRAINT fk_auth_sessions_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id)
                                       ON DELETE CASCADE,

                               CONSTRAINT uq_auth_sessions_user
                                   UNIQUE (user_id),

                               CONSTRAINT uq_auth_sessions_refresh_token
                                   UNIQUE (refresh_token_hash),

                               CONSTRAINT chk_auth_sessions_expiration
                                   CHECK (expires_at > created_at),

                               CONSTRAINT chk_auth_sessions_token_hash
                                   CHECK (refresh_token_hash ~ '^[0-9a-f]{64}$')
    );