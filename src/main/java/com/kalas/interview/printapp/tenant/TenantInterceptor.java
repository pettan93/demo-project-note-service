package com.kalas.interview.printapp.tenant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kalas.interview.printapp.repository.TenantRepository;
import com.kalas.interview.printapp.web.error.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.UUID;

@Component
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-Id";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TenantRepository tenantRepository;

    public TenantInterceptor(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String tenantIdHeader = request.getHeader(TENANT_HEADER);

        if (tenantIdHeader == null || tenantIdHeader.isBlank()) {
            writeError(response, "MISSING_TENANT", "X-Tenant-Id header is required");
            return false;
        }

        try {
            UUID tenantId = UUID.fromString(tenantIdHeader);

            if (!tenantRepository.existsById(tenantId)) {
                writeError(response, "UNKNOWN_TENANT", "Tenant not found");
                return false;
            }

            TenantContext.setTenantId(tenantId);
            return true;
        } catch (IllegalArgumentException e) {
            writeError(response, "INVALID_TENANT", "X-Tenant-Id must be a valid UUID");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContext.clear();
    }

    private void writeError(HttpServletResponse response, String code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json");
        ErrorResponse error = new ErrorResponse(code, message);
        response.getWriter().write(objectMapper.writeValueAsString(error));
    }
}
