package com.bookwise.api.dto;

import com.bookwise.api.enums.AppointmentStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AppointmentResponseDto(Long id, Long tenantId, Long employeeId, Long customerId, Long serviceId,
    OffsetDateTime startAt, OffsetDateTime endAt, AppointmentStatus status, String serviceNameSnapshot, Integer durationMinutesSnapshot,
                                     BigDecimal  priceSnapshot,OffsetDateTime cancelledAt,OffsetDateTime createdAt) {
}
