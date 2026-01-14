-- Seed data for demo tenant: 123e4567-e89b-12d3-a456-426614174000

-- Insert demo tenant
INSERT INTO tenant (id, name, created_at) VALUES
    ('123e4567-e89b-12d3-a456-426614174000', 'Demo Company', CURRENT_TIMESTAMP);

-- Insert sample users
INSERT INTO app_user (tenant_id, email, display_name) VALUES
    ('123e4567-e89b-12d3-a456-426614174000', 'alice@example.com', 'Alice Johnson'),
    ('123e4567-e89b-12d3-a456-426614174000', 'bob@example.com', 'Bob Smith'),
    ('123e4567-e89b-12d3-a456-426614174000', 'carol@example.com', 'Carol Williams');

-- Insert sample printers
INSERT INTO printer (tenant_id, name, location) VALUES
    ('123e4567-e89b-12d3-a456-426614174000', 'Office Printer 1', 'Floor 1 - Room 101'),
    ('123e4567-e89b-12d3-a456-426614174000', 'Office Printer 2', 'Floor 2 - Room 205'),
    ('123e4567-e89b-12d3-a456-426614174000', 'Color Printer', 'Floor 1 - Room 115');

-- Insert sample print jobs
INSERT INTO print_job (tenant_id, user_id, printer_id, title, pages, status, created_at) VALUES
    ('123e4567-e89b-12d3-a456-426614174000', 1, 1, 'Quarterly Report Q4 2023', 25, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '2 days'),
    ('123e4567-e89b-12d3-a456-426614174000', 1, 3, 'Marketing Brochure', 8, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '1 day'),
    ('123e4567-e89b-12d3-a456-426614174000', 2, 1, 'Meeting Notes', 3, 'PRINTING', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
    ('123e4567-e89b-12d3-a456-426614174000', 2, 2, 'Project Proposal', 15, 'QUEUED', CURRENT_TIMESTAMP - INTERVAL '30 minutes'),
    ('123e4567-e89b-12d3-a456-426614174000', 3, 3, 'Annual Budget', 42, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '5 hours');
