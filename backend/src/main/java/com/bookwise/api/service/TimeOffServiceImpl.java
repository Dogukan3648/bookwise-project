package com.bookwise.api.service;

import com.bookwise.api.entity.Appointment;
import com.bookwise.api.entity.Employee;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.entity.TimeOff;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.AppointmentRepository;
import com.bookwise.api.repository.EmployeeRepository;
import com.bookwise.api.repository.TenantRepository;
import com.bookwise.api.repository.TimeOffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class TimeOffServiceImpl implements TimeOffService{
    private TimeOffRepository timeOffRepository;
    private EmployeeRepository employeeRepository;
    private TenantRepository tenantRepository;
    private AppointmentRepository appointmentRepository;
    private TenantService tenantService;

    @Autowired
    public TimeOffServiceImpl(TimeOffRepository timeOffRepository,EmployeeRepository employeeRepository,TenantRepository tenantRepository,
                              AppointmentRepository appointmentRepository,TenantService tenantService){
        this.timeOffRepository = timeOffRepository;
        this.employeeRepository = employeeRepository;
        this.tenantRepository = tenantRepository;
        this.appointmentRepository = appointmentRepository;
        this.tenantService = tenantService;
    }

    @Override
    @Transactional
    public TimeOff save(Long tenantId, Long userId, Long employeeId, TimeOff timeOff) {
        Tenant tenant = getTenantForUpdate(tenantId,userId);
        Employee employee = getEmployee(tenantId,employeeId);

        validateTimeOff(timeOff);

        checkOverlap(tenantId,employeeId,null,timeOff);

        checkAppointments(tenantId,employeeId,timeOff);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        TimeOff newTimeOff = new TimeOff();

        newTimeOff.setTenant(tenant);
        newTimeOff.setEmployee(employee);
        newTimeOff.setStartAt(timeOff.getStartAt().withOffsetSameInstant(ZoneOffset.UTC));
        newTimeOff.setEndAt(timeOff.getEndAt().withOffsetSameInstant(ZoneOffset.UTC));
        newTimeOff.setReason(timeOff.getReason());
        newTimeOff.setCreatedAt(now);
        newTimeOff.setUpdatedAt(now);

        return timeOffRepository.save(newTimeOff);
    }

    @Override
    public TimeOff findById(Long tenantId, Long userId, Long timeOffId) {
        tenantService.findById(tenantId,userId);

        return getTimeOff(tenantId,timeOffId);
    }

    @Override
    public List<TimeOff> findAllByEmployeeId(Long tenantId, Long userId, Long employeeId) {
        tenantService.findById(tenantId,userId);

        getEmployee(tenantId,employeeId);

        return timeOffRepository.findAllByTenantIdAndEmployeeIdOrderByStartAtAsc(tenantId,employeeId);
    }

    @Override
    @Transactional
    public TimeOff update(Long tenantId, Long userId, Long timeOffId, TimeOff timeOff) {
        getTenantForUpdate(tenantId,userId);

        TimeOff existingTimeOff = getTimeOff(tenantId,timeOffId);

        validateTimeOff(timeOff);

        Long employeeId = existingTimeOff.getEmployee().getId();

        checkOverlap(tenantId,employeeId,timeOffId,timeOff);

        checkAppointments(tenantId,employeeId,timeOff);

        existingTimeOff.setStartAt(timeOff.getStartAt().withOffsetSameInstant(ZoneOffset.UTC));
        existingTimeOff.setEndAt(timeOff.getEndAt().withOffsetSameInstant(ZoneOffset.UTC));
        existingTimeOff.setReason(timeOff.getReason());
        existingTimeOff.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return timeOffRepository.save(existingTimeOff);
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long timeOffId) {
        getTenantForUpdate(tenantId,userId);

        TimeOff timeOff = getTimeOff(tenantId,timeOffId);

        timeOffRepository.delete(timeOff);
    }



    private TimeOff getTimeOff(Long tenantId,Long timeOffId){
        return timeOffRepository.findByTenantIdAndId(tenantId,timeOffId)
                .orElseThrow(() -> new BookwiseException("Time off not found", HttpStatus.NOT_FOUND));
    }
    private Employee getEmployee(Long tenantId,Long employeeId) {
        return employeeRepository.findByTenantIdAndId(tenantId,employeeId)
                .orElseThrow(() -> new BookwiseException("Employee not found",HttpStatus.NOT_FOUND));
    }

    private Tenant getTenantForUpdate(Long tenantId,Long userId) {
        Tenant tenant = tenantRepository.findByIdForUpdate(tenantId).filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));

        tenantService.findById(tenantId,userId);

        return tenant;
    }
    private void validateTimeOff(TimeOff timeOff) {

        if (timeOff == null
                || timeOff.getStartAt() == null
                || timeOff.getEndAt() == null
                || !timeOff.getEndAt().isAfter(timeOff.getStartAt())) {

            throw new BookwiseException(
                    "Invalid time off interval", HttpStatus.BAD_REQUEST);
        }

        if (timeOff.getReason() != null
                && timeOff.getReason().length() > 255) {

            throw new BookwiseException(
                    "Invalid time off reason", HttpStatus.BAD_REQUEST);
        }
    }

    private void checkOverlap(Long tenantId, Long employeeId,
                              Long timeOffId, TimeOff timeOff) {

        List<TimeOff> overlappingTimeOffs = timeOffRepository
                .findAllByTenantIdAndEmployeeIdAndStartAtLessThanAndEndAtGreaterThan(
                        tenantId, employeeId,
                        timeOff.getEndAt(), timeOff.getStartAt());

        for (TimeOff existingTimeOff : overlappingTimeOffs) {

            if (!existingTimeOff.getId().equals(timeOffId)) {

                throw new BookwiseException(
                        "Time off intervals overlap", HttpStatus.CONFLICT);
            }
        }
    }

    private void checkAppointments(Long tenantId, Long employeeId,
                                   TimeOff timeOff) {

        List<Appointment> appointments = appointmentRepository
                .findOverlappingAppointments(
                        tenantId, employeeId,
                        timeOff.getStartAt(), timeOff.getEndAt());

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        for (Appointment appointment : appointments) {

            if (appointment.getStatus() == AppointmentStatus.CONFIRMED
                    && appointment.getEndAt().isAfter(now)) {

                throw new BookwiseException(
                        "Time off conflicts with existing appointments",
                        HttpStatus.CONFLICT);
            }
        }
    }
}
