package com.kalas.interview.printapp.tenant;

import java.util.UUID;

/**
 * Thread-local storage for the current tenant ID.
 *
 * <p>The tenant is set once per request by {@link TenantInterceptor#preHandle}
 * and automatically cleared by {@link TenantInterceptor#afterCompletion}.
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
