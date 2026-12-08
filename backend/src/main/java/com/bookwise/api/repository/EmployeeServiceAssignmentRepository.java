package com.bookwise.api.repository;

import com.bookwise.api.entity.EmployeeServiceAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeServiceAssignmentRepository extends JpaRepository<EmployeeServiceAssignment,Long> {
    Optional<EmployeeServiceAssignment> findByTenantIdAndEmployeeIdAndServiceId
            (Long tenantId,Long employeeId,Long serviceId);

    boolean existsByTenantIdAndEmployeeIdAndServiceIdAndActiveTrue(
            Long tenantId, Long employeeId, Long serviceId);

    List<EmployeeServiceAssignment> findAllByTenantIdAndEmployeeIdAndActiveTrue
            (Long tenantId,Long employeeId);

    List<EmployeeServiceAssignment> findAllByTenantIdAndServiceIdAndActiveTrue
            (Long tenantId,Long serviceId);
}
