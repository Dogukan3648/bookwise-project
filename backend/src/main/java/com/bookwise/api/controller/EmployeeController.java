package com.bookwise.api.controller;

import com.bookwise.api.dto.EmployeeRequestDto;
import com.bookwise.api.dto.EmployeeResponseDto;
import com.bookwise.api.entity.Employee;
import com.bookwise.api.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    @PostMapping("/{tenantId}/{membershipId}")
    public EmployeeResponseDto save(@PathVariable Long tenantId, @PathVariable Long membershipId, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EmployeeRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(employeeService.save(tenantId,userId,membershipId,toEntity(dto)));
    }

    @GetMapping("/{tenantId}")
    public List<EmployeeResponseDto> findAll(@PathVariable Long tenantId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return employeeService.findAll(tenantId,userId).stream().map(this::toDto).toList();
    }

    @GetMapping("/{tenantId}/{employeeId}")
    public EmployeeResponseDto findById(@PathVariable Long tenantId,@PathVariable Long employeeId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(employeeService.findById(tenantId,userId,employeeId));
    }

    @GetMapping("/slug/{slug}/services/{serviceId}")
    public List<EmployeeResponseDto> findActiveEmployeesByService(@PathVariable String slug,@PathVariable Long serviceId){
        return employeeService.findActiveEmployeesByServiceId(slug,serviceId).stream().map(this::toDto).toList();
    }

    @PutMapping("/{tenantId}/{employeeId}")
    public EmployeeResponseDto update(@PathVariable Long tenantId,@PathVariable Long employeeId,
                                      @AuthenticationPrincipal Jwt jwt,@Valid @RequestBody EmployeeRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(employeeService.update(tenantId,userId,employeeId,toEntity(dto)));
    }

    @DeleteMapping("/{tenantId}/{employeeId}")
    public void delete(@PathVariable Long tenantId,@PathVariable Long employeeId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        employeeService.delete(tenantId,userId,employeeId);
    }

    private Employee toEntity(EmployeeRequestDto dto){
        Employee employee = new Employee();

        employee.setDisplayName(dto.displayName());
        employee.setBio(dto.bio());

        return employee;
    }
    private EmployeeResponseDto toDto(Employee employee){
        return new EmployeeResponseDto(
          employee.getId(),
          employee.getDisplayName(),
          employee.getBio(),
          employee.isActive()
        );
    }
}
