package com.bookwise.api.repository;

import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.enums.TenantRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantMembershipRepository extends JpaRepository<TenantMembership, Long> {

    Optional<TenantMembership> findByTenantIdAndUserId(Long tenantId, Long userId);

    Optional<TenantMembership> findByTenantIdAndUserIdAndActiveTrue(Long tenantId, Long userId);

    Optional<TenantMembership> findByTenantIdAndId(Long tenantId, Long id);

    List<TenantMembership> findAllByTenantIdAndActiveTrue(Long tenantId);

    List<TenantMembership> findAllByUserIdAndActiveTrueAndTenantActiveTrue(Long userId);

    long countByTenantIdAndRoleAndActiveTrue(Long tenantId, TenantRole role);
}