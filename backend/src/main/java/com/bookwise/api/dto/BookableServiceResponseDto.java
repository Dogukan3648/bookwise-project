package com.bookwise.api.dto;

import java.math.BigDecimal;

public record BookableServiceResponseDto(Long id, String name, String description, Integer durationMinutes,
                                         BigDecimal price,boolean active) {
}
