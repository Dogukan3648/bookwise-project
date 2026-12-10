package com.bookwise.api.service;

import com.bookwise.api.entity.WorkingHour;

import java.util.List;

public interface WorkingHourService {
    WorkingHour save(Long tenantId,Long userId,Long employeeId,WorkingHour workingHour);

    WorkingHour findById(Long tenantId,Long userId,Long workingHourId);

    List<WorkingHour> findAllByEmployeeId(Long tenantId,Long userId,Long employeeId);

    WorkingHour update(Long tenantId,Long userId,Long workingHourId,WorkingHour workingHour);

    void delete(Long tenantId,Long userId,Long workingHourId);
}
