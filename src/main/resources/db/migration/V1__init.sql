-- Create tenant table
CREATE TABLE tenant (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create app_user table
CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    tenant_id UUID NOT NULL,
    email TEXT NOT NULL,
    display_name TEXT NOT NULL,
    CONSTRAINT uk_app_user_tenant_email UNIQUE (tenant_id, email),
    CONSTRAINT fk_app_user_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(id)
);

-- Create printer table
CREATE TABLE printer (
    id BIGSERIAL PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name TEXT NOT NULL,
    location TEXT,
    CONSTRAINT fk_printer_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(id)
);

-- Create print_job table
CREATE TABLE print_job (
    id BIGSERIAL PRIMARY KEY,
    tenant_id UUID NOT NULL,
    user_id BIGINT NOT NULL,
    printer_id BIGINT NOT NULL,
    title TEXT NOT NULL,
    pages INT NOT NULL,
    status TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_print_job_tenant FOREIGN KEY (tenant_id) REFERENCES tenant(id)
);

-- Create indexes for efficient tenant-scoped queries
CREATE INDEX idx_print_job_tenant_created ON print_job(tenant_id, created_at DESC);
CREATE INDEX idx_print_job_tenant_status ON print_job(tenant_id, status);
CREATE INDEX idx_print_job_tenant_user ON print_job(tenant_id, user_id);
CREATE INDEX idx_print_job_tenant_printer ON print_job(tenant_id, printer_id);
