package com.bookwise.api.dto;

import java.time.OffsetDateTime;

public record TimeOffResponseDto(Long id, Long employeeId, OffsetDateTime startAt,OffsetDateTime endAt,String reason) {
}
