package com.company.rims.common.context;

import java.util.UUID;

public final class TenantStoreContext {
    private static final ThreadLocal<UUID> TENANT = new ThreadLocal<>();
    private static final ThreadLocal<UUID> STORE = new ThreadLocal<>();

    private TenantStoreContext() {}

    public static void set(UUID tenantId, UUID storeId) { TENANT.set(tenantId); STORE.set(storeId); }
    public static UUID tenantId() { return TENANT.get(); }
    public static UUID storeId() { return STORE.get(); }

    public static void clear() { TENANT.remove(); STORE.remove(); }
}
