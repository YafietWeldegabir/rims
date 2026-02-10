-- Extensions
--CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =========================
-- TENANT & STORE
-- =========================
CREATE TABLE tenant (
                        id uuid PRIMARY KEY,
                        name varchar(200) NOT NULL,
                        currency varchar(10) NOT NULL DEFAULT 'USD',
                        timezone varchar(64) NOT NULL DEFAULT 'America/Chicago',
                        status varchar(30) NOT NULL DEFAULT 'ACTIVE',
                        created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE store (
                       id uuid PRIMARY KEY,
                       tenant_id uuid NOT NULL REFERENCES tenant(id) ON DELETE CASCADE,
                       code varchar(50) NOT NULL,
                       name varchar(200) NOT NULL,
                       address text,
                       phone varchar(50),
                       timezone varchar(64),
                       status varchar(30) NOT NULL DEFAULT 'ACTIVE',
                       created_at timestamptz NOT NULL DEFAULT now(),
                       CONSTRAINT uq_store_code_per_tenant UNIQUE (tenant_id, code)
);

CREATE INDEX idx_store_tenant ON store(tenant_id);

-- =========================
-- USERS + STORE ASSIGNMENT
-- =========================
CREATE TABLE app_user (
                          id uuid PRIMARY KEY,
                          tenant_id uuid NOT NULL REFERENCES tenant(id) ON DELETE CASCADE,
                          email varchar(254) NOT NULL,
                          password_hash varchar(255) NOT NULL,
                          full_name varchar(200),
                          status varchar(30) NOT NULL DEFAULT 'ACTIVE',
                          last_login_at timestamptz,
                          created_at timestamptz NOT NULL DEFAULT now(),
                          CONSTRAINT uq_user_email_per_tenant UNIQUE (tenant_id, email)
);

CREATE INDEX idx_user_tenant ON app_user(tenant_id);

CREATE TABLE user_store (
                            user_id uuid NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
                            store_id uuid NOT NULL REFERENCES store(id) ON DELETE CASCADE,
                            created_at timestamptz NOT NULL DEFAULT now(),
                            PRIMARY KEY (user_id, store_id)
);

CREATE INDEX idx_user_store_store ON user_store(store_id);

-- =========================
-- RBAC
-- =========================
CREATE TABLE role (
                      id uuid PRIMARY KEY,
                      tenant_id uuid NOT NULL REFERENCES tenant(id) ON DELETE CASCADE,
                      name varchar(80) NOT NULL,
                      scope varchar(20) NOT NULL DEFAULT 'STORE', -- TENANT or STORE
                      created_at timestamptz NOT NULL DEFAULT now(),
                      CONSTRAINT uq_role_name_per_tenant UNIQUE (tenant_id, name)
);

CREATE TABLE permission (
                            code varchar(120) PRIMARY KEY,
                            description varchar(255)
);

CREATE TABLE role_permission (
                                 role_id uuid NOT NULL REFERENCES role(id) ON DELETE CASCADE,
                                 permission_code varchar(120) NOT NULL REFERENCES permission(code) ON DELETE CASCADE,
                                 PRIMARY KEY (role_id, permission_code)
);

CREATE TABLE user_role (
                           user_id uuid NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
                           role_id uuid NOT NULL REFERENCES role(id) ON DELETE CASCADE,
                           created_at timestamptz NOT NULL DEFAULT now(),
                           PRIMARY KEY (user_id, role_id)
);

-- =========================
-- AUDIT LOG
-- =========================
CREATE TABLE audit_log (
                           id uuid PRIMARY KEY,
                           tenant_id uuid NOT NULL REFERENCES tenant(id) ON DELETE CASCADE,
                           store_id uuid REFERENCES store(id) ON DELETE SET NULL,
                           user_id uuid REFERENCES app_user(id) ON DELETE SET NULL,
                           action varchar(80) NOT NULL,
                           entity_type varchar(80),
                           entity_id uuid,
                           metadata_json jsonb,
                           created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_tenant_store ON audit_log(tenant_id, store_id);
CREATE INDEX idx_audit_created_at ON audit_log(created_at);
