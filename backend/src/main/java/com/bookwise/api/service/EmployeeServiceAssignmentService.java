package com.bookwise.api.service;

import com.bookwise.api.entity.EmployeeServiceAssignment;

import java.util.List;

public interface EmployeeServiceAssignmentService {
    EmployeeServiceAssignment save(Long tenantId,Long userId,Long employeeId,Long serviceId);

    List<EmployeeServiceAssignment> findAllByEmployeeId(Long tenantId,Long userId,Long employeeId);

    List<EmployeeServiceAssignment> findAllByServiceId(Long tenantId,Long userId,Long serviceId);

    void delete(Long tenantId,Long userId,Long employeeId,Long serviceId);
}
