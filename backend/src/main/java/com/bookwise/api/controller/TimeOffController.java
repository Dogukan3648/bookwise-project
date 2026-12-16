package com.bookwise.api.controller;

import com.bookwise.api.dto.TimeOffRequestDto;
import com.bookwise.api.dto.TimeOffResponseDto;
import com.bookwise.api.entity.TimeOff;
import com.bookwise.api.service.TimeOffService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/time-offs")
public class TimeOffController {
    private TimeOffService timeOffService;

    @Autowired
    public TimeOffController(TimeOffService timeOffService){
        this.timeOffService = timeOffService;
    }

    @PostMapping("/{tenantId}/{employeeId}")
    public TimeOffResponseDto save(@PathVariable Long tenantId, @PathVariable Long employeeId,
                                   @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TimeOffRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(timeOffService.save(tenantId,userId,employeeId,toEntity(dto)));
    }

    @GetMapping("/{tenantId}/{timeOffId}")
    public TimeOffResponseDto findById(@PathVariable Long tenantId,@PathVariable Long timeOffId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(timeOffService.findById(tenantId,userId,timeOffId));
    }
    @GetMapping("/{tenantId}/employees/{employeeId}")
    public List<TimeOffResponseDto> findAllByEmployeeId(@PathVariable Long tenantId,@PathVariable Long employeeId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return timeOffService.findAllByEmployeeId(tenantId,userId,employeeId).stream().map(this::toDto).toList();
    }
    @PutMapping("/{tenantId}/{timeOffId}")
    public TimeOffResponseDto update(@PathVariable Long tenantId,@PathVariable Long timeOffId,
                                     @AuthenticationPrincipal Jwt jwt,@Valid @RequestBody TimeOffRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(timeOffService.update(tenantId,userId,timeOffId,toEntity(dto)));
    }

    @DeleteMapping("/{tenantId}/{timeOffId}")
    public void delete(@PathVariable Long tenantId,@PathVariable Long timeOffId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        timeOffService.delete(tenantId,userId,timeOffId);
    }

    private TimeOff toEntity(TimeOffRequestDto dto){
        TimeOff timeOff = new TimeOff();

        timeOff.setStartAt(dto.startAt());
        timeOff.setEndAt(dto.endAt());
        timeOff.setReason(dto.reason());

        return timeOff;
    }

    private TimeOffResponseDto toDto(TimeOff timeOff){
        return new TimeOffResponseDto(
          timeOff.getId(),
          timeOff.getEmployee().getId(),
          timeOff.getStartAt(),
          timeOff.getEndAt(),
          timeOff.getReason()
        );
    }
}
