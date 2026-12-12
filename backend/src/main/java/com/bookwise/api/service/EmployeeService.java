package com.bookwise.api.service;

import com.bookwise.api.entity.Employee;

import java.util.List;

public interface EmployeeService {
    Employee save(Long tenantId,Long userId,Long membershipId,Employee employee);

    Employee findById(Long tenantId,Long userId,Long employeeId);

    List<Employee> findAll(Long tenantId,Long userId);

    List<Employee> findActiveEmployeesByServiceId(String slug,Long serviceId);

    Employee update(Long tenantId,Long userId,Long employeeId,Employee employee);

    void delete(Long tenantId,Long userId,Long employeeId);
}
