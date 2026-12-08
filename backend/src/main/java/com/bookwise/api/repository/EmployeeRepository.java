package com.bookwise.api.repository;

import com.bookwise.api.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    Optional<Employee> findByTenantIdAndId(Long tenantId,Long id);
    Optional<Employee> findByTenantIdAndIdAndActiveTrue(Long tenantId,Long id);
    Optional<Employee> findByTenantIdAndMembershipId(Long tenantId,Long membershipId);
    List<Employee> findAllByTenantId(Long tenantId);
    List<Employee> findAllByTenantIdAndActiveTrue(Long tenantId);
}
