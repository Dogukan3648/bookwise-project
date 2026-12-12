package com.bookwise.api.repository;

import com.bookwise.api.entity.Appointment;
import com.bookwise.api.enums.AppointmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Optional<Appointment> findByTenantIdAndId(Long tenantId, Long id);

    Optional<Appointment> findByIdAndCustomerId(Long id, Long customerId);

    List<Appointment> findAllByCustomerIdOrderByStartAtDesc(Long customerId);

    List<Appointment> findAllByTenantIdOrderByStartAtAsc(Long tenantId);

    List<Appointment> findAllByTenantIdAndEmployeeIdOrderByStartAtAsc(
            Long tenantId, Long employeeId);

    List<Appointment> findAllByTenantIdAndStatusAndEndAtGreaterThan(
            Long tenantId, AppointmentStatus status, OffsetDateTime endAt);

    boolean existsByTenantId(Long tenantId);

    boolean existsByTenantIdAndEmployeeIdAndStatusAndEndAtGreaterThan(
            Long tenantId, Long employeeId,
            AppointmentStatus status, OffsetDateTime endAt);

    boolean existsByTenantIdAndEmployeeIdAndServiceIdAndStatusAndEndAtGreaterThan(
            Long tenantId, Long employeeId, Long serviceId,
            AppointmentStatus status, OffsetDateTime endAt);

    boolean existsByTenantIdAndStatus(Long tenantId,AppointmentStatus status);

    List<Appointment> findAllByTenantIdAndEmployeeIdAndStatusAndEndAtGreaterThan(Long tenantId,Long employeeId,AppointmentStatus status,OffsetDateTime endAt);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.tenant.id = :tenantId
            AND a.employee.id = :employeeId
            AND a.status <> com.bookwise.api.enums.AppointmentStatus.CANCELLED
            AND a.startAt < :endAt
            AND a.endAt > :startAt
            """)
    List<Appointment> findOverlappingAppointments(
            @Param("tenantId") Long tenantId,
            @Param("employeeId") Long employeeId,
            @Param("startAt") OffsetDateTime startAt,
            @Param("endAt") OffsetDateTime endAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.tenant.id = :tenantId AND a.id = :id")
    Optional<Appointment> findByIdForUpdate(
            @Param("tenantId") Long tenantId,
            @Param("id") Long id);
}