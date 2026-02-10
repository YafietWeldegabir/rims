-- Permissions
INSERT INTO permission(code, description) VALUES
                                              ('STORE_MANAGE','Create/update stores'),
                                              ('USER_MANAGE','Create/update users'),
                                              ('ROLE_MANAGE','Manage roles and permissions'),
                                              ('SALE_CREATE','Create sales'),
                                              ('SALE_REFUND','Refund sales'),
                                              ('INVOICE_PRINT','Print invoices'),
                                              ('PRODUCT_MANAGE','Manage products'),
                                              ('INVENTORY_ADJUST','Adjust inventory'),
                                              ('REPORT_VIEW','View reports'),
                                              ('AUDIT_VIEW','View audit logs')
    ON CONFLICT (code) DO NOTHING;

-- Default tenant
INSERT INTO tenant(id, name) VALUES ('00000000-0000-0000-0000-000000000001', 'Default Retailer')
    ON CONFLICT DO NOTHING;

-- Default store
INSERT INTO store(id, tenant_id, code, name, timezone)
VALUES ('00000000-0000-0000-0000-000000000101',
        '00000000-0000-0000-0000-000000000001',
        'MAIN', 'Main Store', 'America/Chicago')
    ON CONFLICT DO NOTHING;

-- Roles
INSERT INTO role(id, tenant_id, name, scope) VALUES
                                                 ('00000000-0000-0000-0000-000000001001', '00000000-0000-0000-0000-000000000001', 'OWNER', 'TENANT'),
                                                 ('00000000-0000-0000-0000-000000001002', '00000000-0000-0000-0000-000000000001', 'ADMIN', 'TENANT'),
                                                 ('00000000-0000-0000-0000-000000001003', '00000000-0000-0000-0000-000000000001', 'SALESMAN', 'STORE')
    ON CONFLICT DO NOTHING;

-- Role permissions
-- OWNER gets everything
INSERT INTO role_permission(role_id, permission_code)
SELECT '00000000-0000-0000-0000-000000001001', code FROM permission
    ON CONFLICT DO NOTHING;

-- ADMIN gets most
INSERT INTO role_permission(role_id, permission_code) VALUES
                                                          ('00000000-0000-0000-0000-000000001002','STORE_MANAGE'),
                                                          ('00000000-0000-0000-0000-000000001002','USER_MANAGE'),
                                                          ('00000000-0000-0000-0000-000000001002','ROLE_MANAGE'),
                                                          ('00000000-0000-0000-0000-000000001002','PRODUCT_MANAGE'),
                                                          ('00000000-0000-0000-0000-000000001002','INVENTORY_ADJUST'),
                                                          ('00000000-0000-0000-0000-000000001002','REPORT_VIEW'),
                                                          ('00000000-0000-0000-0000-000000001002','AUDIT_VIEW'),
                                                          ('00000000-0000-0000-0000-000000001002','SALE_CREATE'),
                                                          ('00000000-0000-0000-0000-000000001002','SALE_REFUND'),
                                                          ('00000000-0000-0000-0000-000000001002','INVOICE_PRINT')
    ON CONFLICT DO NOTHING;

-- SALESMAN minimal
INSERT INTO role_permission(role_id, permission_code) VALUES
                                                          ('00000000-0000-0000-0000-000000001003','SALE_CREATE'),
                                                          ('00000000-0000-0000-0000-000000001003','INVOICE_PRINT')
    ON CONFLICT DO NOTHING;

-- Default OWNER user (password: ChangeMe123!)
-- NOTE: bcrypt hash for "ChangeMe123!" (generate your own in production)
INSERT INTO app_user(id, tenant_id, email, password_hash, full_name)
VALUES ('00000000-0000-0000-0000-000000009001',
        '00000000-0000-0000-0000-000000000001',
        'owner@demo.com',
        '$2a$10$w0C8cI9j7J4oJ9mWn7bT2.0m0yYkRkKp8qHnqKc4gGZpQv5cQyYB2',
        'Demo Owner')
    ON CONFLICT DO NOTHING;

-- Assign OWNER role
INSERT INTO user_role(user_id, role_id)
VALUES ('00000000-0000-0000-0000-000000009001', '00000000-0000-0000-0000-000000001001')
    ON CONFLICT DO NOTHING;

-- Assign owner to MAIN store (so store-scoped routes work too)
INSERT INTO user_store(user_id, store_id)
VALUES ('00000000-0000-0000-0000-000000009001', '00000000-0000-0000-0000-000000000101')
    ON CONFLICT DO NOTHING;
