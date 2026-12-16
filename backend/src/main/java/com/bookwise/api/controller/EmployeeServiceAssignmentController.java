package com.bookwise.api.controller;

import com.bookwise.api.dto.EmployeeServiceAssignmentResponseDto;
import com.bookwise.api.entity.EmployeeServiceAssignment;
import com.bookwise.api.service.EmployeeServiceAssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employee-services")
public class EmployeeServiceAssignmentController {
    private EmployeeServiceAssignmentService employeeServiceAssignmentService;

    @Autowired
    public EmployeeServiceAssignmentController(EmployeeServiceAssignmentService employeeServiceAssignmentService){
        this.employeeServiceAssignmentService = employeeServiceAssignmentService;
    }

    @PostMapping("/{tenantId}/{employeeId}/{serviceId}")
    public EmployeeServiceAssignmentResponseDto save(@PathVariable Long tenantId,
                                                     @PathVariable Long employeeId,
                                                     @PathVariable Long serviceId,
                                                     @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(employeeServiceAssignmentService.save(tenantId,userId,employeeId,serviceId));
    }

    @GetMapping("/{tenantId}/employees/{employeeId}")
    public List<EmployeeServiceAssignmentResponseDto> findAllByEmployeeId(@PathVariable Long tenantId,
                                                                          @PathVariable Long employeeId,
                                                                          @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return employeeServiceAssignmentService.findAllByEmployeeId(tenantId,userId,employeeId)
                .stream().map(this::toDto).toList();
    }

    @GetMapping("/{tenantId}/services/{serviceId}")
    public List<EmployeeServiceAssignmentResponseDto> findAllByServiceId(@PathVariable Long tenantId,
                                                                         @PathVariable Long serviceId,
                                                                         @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return employeeServiceAssignmentService.findAllByServiceId(tenantId,userId,serviceId)
                .stream().map(this::toDto).toList();
    }

    @DeleteMapping("/{tenantId}/{employeeId}/{serviceId}")
    public void delete(@PathVariable Long tenantId,
                       @PathVariable Long employeeId,
                       @PathVariable Long serviceId,
                       @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        employeeServiceAssignmentService.delete(tenantId,userId,employeeId,serviceId);
    }

    private EmployeeServiceAssignmentResponseDto toDto(EmployeeServiceAssignment assignment){
        return new EmployeeServiceAssignmentResponseDto(
                assignment.getId(),
                assignment.getEmployee().getId(),
                assignment.getService().getId(),
                assignment.isActive()
        );
    }
}