package com.bookwise.api.repository;

import com.bookwise.api.entity.WorkingHour;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkingHourRepository extends JpaRepository<WorkingHour, Long> {

    Optional<WorkingHour> findByTenantIdAndId(Long tenantId, Long id);

    List<WorkingHour> findAllByTenantIdAndEmployeeIdOrderByDayOfWeekAscStartMinuteAsc(
            Long tenantId, Long employeeId);

    List<WorkingHour> findAllByTenantIdAndEmployeeIdAndDayOfWeekOrderByStartMinuteAsc(
            Long tenantId, Long employeeId, Short dayOfWeek);
}