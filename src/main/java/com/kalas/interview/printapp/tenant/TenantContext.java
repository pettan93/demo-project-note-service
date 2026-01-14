package com.kalas.interview.printapp.tenant;

import java.util.UUID;

/**
 * Thread-local storage for the current tenant ID.
 *
 */
public class TenantContext {

    private static final ThreadLocal<UUID> tenantId = new ThreadLocal<>();

    public static void setTenantId(UUID id) {
        tenantId.set(id);
    }

    public static UUID getTenantId() {
        return tenantId.get();
    }

    public static void clear() {
        tenantId.remove();
    }
}
