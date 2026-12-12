package com.bookwise.api.service;

import com.bookwise.api.entity.TimeOff;

import java.util.List;

public interface TimeOffService {
    TimeOff save(Long tenantId,Long userId,Long employeeId,TimeOff timeOff);

    TimeOff findById(Long tenantId,Long userId,Long timeOffId);

    List<TimeOff> findAllByEmployeeId(Long tenantId,Long userId,Long employeeId);

    TimeOff update(Long tenantId,Long userId,Long timeOffId,TimeOff timeOff);

    void delete(Long tenantId,Long userId,Long timeOffId);
}
