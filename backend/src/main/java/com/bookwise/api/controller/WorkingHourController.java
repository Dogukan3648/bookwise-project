package com.bookwise.api.controller;

import com.bookwise.api.dto.WorkingHourRequestDto;
import com.bookwise.api.dto.WorkingHourResponseDto;
import com.bookwise.api.entity.WorkingHour;
import com.bookwise.api.service.WorkingHourService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/working-hours")
public class WorkingHourController {
    private WorkingHourService workingHourService;

    @Autowired
    public WorkingHourController(WorkingHourService workingHourService){
        this.workingHourService = workingHourService;
    }

    @PostMapping("/{tenantId}/{employeeId}")
    public WorkingHourResponseDto save(@PathVariable Long tenantId, @PathVariable Long employeeId,
                                       @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody WorkingHourRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(workingHourService.save(tenantId,userId,employeeId,toEntity(dto)));
    }

    @GetMapping("/{tenantId}/{workingHourId}")
    public WorkingHourResponseDto findById(@PathVariable Long tenantId,@PathVariable Long workingHourId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(workingHourService.findById(tenantId,userId,workingHourId));
    }

    @GetMapping("/{tenantId}/employees/{employeeId}")
    public List<WorkingHourResponseDto> findAllByEmployeeId(@PathVariable Long tenantId,@PathVariable Long employeeId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return workingHourService.findAllByEmployeeId(tenantId,userId,employeeId).stream().map(this::toDto).toList();
    }

    @PutMapping("/{tenantId}/{workingHourId}")
    public WorkingHourResponseDto update(@PathVariable Long tenantId,@PathVariable Long workingHourId,
                                         @AuthenticationPrincipal Jwt jwt,@Valid @RequestBody WorkingHourRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(workingHourService.update(tenantId,userId,workingHourId,toEntity(dto)));
    }

    @DeleteMapping("/{tenantId}/{workingHourId}")
    public void delete(@PathVariable Long tenantId,@PathVariable Long workingHourId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        workingHourService.delete(tenantId,userId,workingHourId);
    }

    private WorkingHour toEntity(WorkingHourRequestDto dto){
        WorkingHour workingHour = new WorkingHour();

        workingHour.setDayOfWeek(dto.dayOfWeek());
        workingHour.setStartMinute(dto.startMinute());
        workingHour.setEndMinute(dto.endMinute());

        return workingHour;
    }
    private WorkingHourResponseDto toDto(WorkingHour workingHour){
        return new WorkingHourResponseDto(
          workingHour.getId(),
          workingHour.getEmployee().getId(),
          workingHour.getDayOfWeek(),
          workingHour.getStartMinute(),
          workingHour.getEndMinute()
        );
    }
}
