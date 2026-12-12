CREATE INDEX idx_memberships_user
    ON tenant_memberships (user_id);

CREATE INDEX idx_memberships_tenant_role
    ON tenant_memberships (tenant_id, role)
    WHERE active = TRUE;

CREATE INDEX idx_invitations_invited_user
    ON tenant_invitations (tenant_id, invited_user_id)
    WHERE accepted_at IS NULL AND revoked_at IS NULL;

CREATE INDEX idx_invitations_invited_by
    ON tenant_invitations (tenant_id, invited_by_membership_id)
    WHERE accepted_at IS NULL AND revoked_at IS NULL;

CREATE INDEX idx_employee_services_service
    ON employee_services (tenant_id, service_id);

CREATE INDEX idx_working_hours_employee_day
    ON working_hours (tenant_id, employee_id, day_of_week, start_minute);

CREATE INDEX idx_time_offs_employee_interval
    ON time_offs (tenant_id, employee_id, start_at, end_at);

CREATE INDEX idx_appointments_customer_start
    ON appointments (customer_id, start_at DESC);

CREATE INDEX idx_appointments_tenant_start
    ON appointments (tenant_id, start_at);

CREATE INDEX idx_appointments_employee_start
    ON appointments (tenant_id, employee_id, start_at);

CREATE INDEX idx_appointments_employee_status_end
    ON appointments (tenant_id, employee_id, status, end_at);

CREATE INDEX idx_appointments_tenant_status
    ON appointments (tenant_id, status);