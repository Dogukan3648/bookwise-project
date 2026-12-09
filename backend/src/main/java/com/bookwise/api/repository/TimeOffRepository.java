package com.bookwise.api.repository;

import com.bookwise.api.entity.TimeOff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TimeOffRepository extends JpaRepository<TimeOff, Long> {

    Optional<TimeOff> findByTenantIdAndId(Long tenantId, Long id);

    List<TimeOff> findAllByTenantIdAndEmployeeIdOrderByStartAtAsc(
            Long tenantId, Long employeeId);

    List<TimeOff> findAllByTenantIdAndEmployeeIdAndStartAtLessThanAndEndAtGreaterThan(
            Long tenantId, Long employeeId, OffsetDateTime endAt, OffsetDateTime startAt);
}