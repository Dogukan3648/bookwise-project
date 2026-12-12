package com.bookwise.api.dto;

public record WorkingHourResponseDto(Long id,Long employeeId,Short dayOfWeek,Short startMinute,Short endMinute) {
}
