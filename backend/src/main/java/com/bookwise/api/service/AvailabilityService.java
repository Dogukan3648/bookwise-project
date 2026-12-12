package com.bookwise.api.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public interface AvailabilityService {
    List<OffsetDateTime> findAvailableSlots(String slug, Long serviceId, Long employeeId, LocalDate date);
}
