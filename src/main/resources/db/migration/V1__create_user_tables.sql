-- ==========================================
-- Users
-- ==========================================

CREATE TABLE users
(
    id             UUID PRIMARY KEY      DEFAULT gen_random_uuid(),

    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100),

    email          VARCHAR(255) NOT NULL,
    phone_number   VARCHAR(20),
    avatar_url     TEXT,

    role           VARCHAR(30)  NOT NULL DEFAULT 'CUSTOMER',
    status         VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',

    email_verified BOOLEAN      NOT NULL DEFAULT FALSE,

    last_login_at  TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_users_role
        CHECK ( role IN ('CUSTOMER', 'ADMIN') ),

    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),

    CONSTRAINT chk_users_email_normalized
        CHECK (email = LOWER(TRIM(email)) AND email <> '')
);

CREATE UNIQUE INDEX uq_users_email
    ON users (email);

-- ==========================================
-- User Credentials
-- ==========================================

CREATE TABLE user_credentials(
    user_id UUID PRIMARY KEY,

    password_hash VARCHAR(255) NOT NULL,

    password_changed_at TIMESTAMPTZ NOT NULL
                             DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMPTZ NOT NULL
                             DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_credentials_user
                             FOREIGN KEY (user_id)
                             REFERENCES users (id)
                             ON DELETE CASCADE
);

-- ==========================================
-- User Identities
-- ==========================================

CREATE TABLE user_identities(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    provider VARCHAR(30) NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_identities_user
                            FOREIGN KEY (user_id)
                            REFERENCES users(id)
                            ON DELETE CASCADE,
    CONSTRAINT uq_user_identities_provider_subject
                            UNIQUE (provider, provider_subject)
);

CREATE INDEX idx_user_identities_user_id
    ON user_identities (user_id);