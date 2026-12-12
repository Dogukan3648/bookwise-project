package com.bookwise.api.service;

import com.bookwise.api.entity.Appointment;
import com.bookwise.api.enums.AppointmentStatus;

import java.time.OffsetDateTime;
import java.util.List;

public interface AppointmentService {
    Appointment save(Long tenantId, Long userId, Long employeeId, Long serviceId, OffsetDateTime startAt);

    Appointment findById(Long tenantId,Long userId,Long appointmentId);

    List<Appointment> findAllByCustomerId(Long userId);

    List<Appointment> findAllByTenantId(Long tenantId,Long userId);

    List<Appointment> findAllByEmployeeId(Long tenantId,Long userId,Long employeeId);

    Appointment cancel(Long tenantId,Long userId,Long appointmentId);

    Appointment updateStatus(Long tenantId, Long userId, Long appointmentId, AppointmentStatus status);
}
