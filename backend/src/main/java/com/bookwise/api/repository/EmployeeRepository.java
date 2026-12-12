package com.bookwise.api.repository;

import com.bookwise.api.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByTenantIdAndId(Long tenantId, Long id);

    Optional<Employee> findByTenantIdAndMembershipId(Long tenantId, Long membershipId);

    List<Employee> findAllByTenantId(Long tenantId);

    List<Employee> findAllByTenantIdAndActiveTrue(Long tenantId);

    @Query("""

        SELECT e FROM Employee e
        WHERE e.tenant.id = :tenantId
        AND e.active = true
        AND e.membership.active = true
        AND e.membership.user.active = true
        AND EXISTS (
            SELECT a.id FROM EmployeeServiceAssignment a
            WHERE a.tenant.id = :tenantId
            AND a.employee.id = e.id
            AND a.service.id = :serviceId
            AND a.service.active = true
            AND a.active = true
        )
        ORDER BY e.displayName ASC, e.id ASC
        
""")
    List<Employee> findActiveEmployeesByServiceId(
            @Param("tenantId") Long tenantId,
            @Param("serviceId") Long serviceId);
}