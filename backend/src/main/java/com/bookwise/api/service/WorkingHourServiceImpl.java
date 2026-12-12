package com.bookwise.api.service;

import com.bookwise.api.entity.Appointment;
import com.bookwise.api.entity.Employee;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.entity.WorkingHour;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.AppointmentRepository;
import com.bookwise.api.repository.EmployeeRepository;
import com.bookwise.api.repository.TenantRepository;
import com.bookwise.api.repository.WorkingHourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.zone.ZoneOffsetTransition;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class WorkingHourServiceImpl implements WorkingHourService {

    private WorkingHourRepository workingHourRepository;
    private EmployeeRepository employeeRepository;
    private TenantRepository tenantRepository;
    private AppointmentRepository appointmentRepository;
    private TenantService tenantService;

    @Autowired
    public WorkingHourServiceImpl(
            WorkingHourRepository workingHourRepository,
            EmployeeRepository employeeRepository,
            TenantRepository tenantRepository,
            AppointmentRepository appointmentRepository,
            TenantService tenantService) {

        this.workingHourRepository = workingHourRepository;
        this.employeeRepository = employeeRepository;
        this.tenantRepository = tenantRepository;
        this.appointmentRepository = appointmentRepository;
        this.tenantService = tenantService;
    }

    @Override
    @Transactional
    public WorkingHour save(Long tenantId, Long userId,
                            Long employeeId, WorkingHour workingHour) {

        Tenant tenant = getTenantForUpdate(tenantId, userId);
        Employee employee = getEmployee(tenantId, employeeId);

        validateWorkingHour(workingHour);

        List<WorkingHour> workingHours = workingHourRepository
                .findAllByTenantIdAndEmployeeIdAndDayOfWeekOrderByStartMinuteAsc(
                        tenantId, employeeId, workingHour.getDayOfWeek());

        checkOverlap(workingHours, workingHour);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        WorkingHour newWorkingHour = new WorkingHour();

        newWorkingHour.setTenant(tenant);
        newWorkingHour.setEmployee(employee);
        newWorkingHour.setDayOfWeek(workingHour.getDayOfWeek());
        newWorkingHour.setStartMinute(workingHour.getStartMinute());
        newWorkingHour.setEndMinute(workingHour.getEndMinute());
        newWorkingHour.setCreatedAt(now);
        newWorkingHour.setUpdatedAt(now);

        return workingHourRepository.save(newWorkingHour);
    }

    @Override
    public WorkingHour findById(Long tenantId, Long userId,
                                Long workingHourId) {

        tenantService.findById(tenantId, userId);

        return getWorkingHour(tenantId, workingHourId);
    }

    @Override
    public List<WorkingHour> findAllByEmployeeId(
            Long tenantId, Long userId, Long employeeId) {

        tenantService.findById(tenantId, userId);

        getEmployee(tenantId, employeeId);

        return workingHourRepository
                .findAllByTenantIdAndEmployeeIdOrderByDayOfWeekAscStartMinuteAsc(
                        tenantId, employeeId);
    }

    @Override
    @Transactional
    public WorkingHour update(Long tenantId, Long userId,
                              Long workingHourId, WorkingHour workingHour) {

        Tenant tenant = getTenantForUpdate(tenantId, userId);

        WorkingHour existingWorkingHour =
                getWorkingHour(tenantId, workingHourId);

        validateWorkingHour(workingHour);

        Long employeeId = existingWorkingHour.getEmployee().getId();

        List<WorkingHour> workingHours = new ArrayList<>(
                workingHourRepository
                        .findAllByTenantIdAndEmployeeIdOrderByDayOfWeekAscStartMinuteAsc(
                                tenantId, employeeId));

        workingHours.removeIf(hour -> hour.getId().equals(workingHourId));

        checkOverlap(workingHours, workingHour);

        workingHours.add(workingHour);

        checkAppointments(tenant, employeeId, workingHours);

        existingWorkingHour.setDayOfWeek(workingHour.getDayOfWeek());
        existingWorkingHour.setStartMinute(workingHour.getStartMinute());
        existingWorkingHour.setEndMinute(workingHour.getEndMinute());
        existingWorkingHour.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return workingHourRepository.save(existingWorkingHour);
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long workingHourId) {

        Tenant tenant = getTenantForUpdate(tenantId, userId);

        WorkingHour workingHour = getWorkingHour(tenantId, workingHourId);

        Long employeeId = workingHour.getEmployee().getId();

        List<WorkingHour> workingHours = new ArrayList<>(
                workingHourRepository
                        .findAllByTenantIdAndEmployeeIdOrderByDayOfWeekAscStartMinuteAsc(
                                tenantId, employeeId));

        workingHours.removeIf(hour -> hour.getId().equals(workingHourId));

        checkAppointments(tenant, employeeId, workingHours);

        workingHourRepository.delete(workingHour);
    }

    private WorkingHour getWorkingHour(Long tenantId, Long workingHourId) {

        return workingHourRepository.findByTenantIdAndId(tenantId, workingHourId)
                .orElseThrow(() -> new BookwiseException(
                        "Working hour not found", HttpStatus.NOT_FOUND));
    }

    private Employee getEmployee(Long tenantId, Long employeeId) {

        return employeeRepository.findByTenantIdAndId(tenantId, employeeId)
                .orElseThrow(() -> new BookwiseException(
                        "Employee not found", HttpStatus.NOT_FOUND));
    }

    private Tenant getTenantForUpdate(Long tenantId, Long userId) {

        Tenant tenant = tenantRepository.findByIdForUpdate(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Tenant not found", HttpStatus.NOT_FOUND));

        tenantService.findById(tenantId, userId);

        return tenant;
    }

    private void validateWorkingHour(WorkingHour workingHour) {

        if (workingHour == null
                || workingHour.getDayOfWeek() == null
                || workingHour.getDayOfWeek() < 1
                || workingHour.getDayOfWeek() > 7) {

            throw new BookwiseException(
                    "Invalid day of week", HttpStatus.BAD_REQUEST);
        }

        if (workingHour.getStartMinute() == null
                || workingHour.getEndMinute() == null
                || workingHour.getStartMinute() < 0
                || workingHour.getStartMinute() >= 1440
                || workingHour.getEndMinute() <= workingHour.getStartMinute()
                || workingHour.getEndMinute() > 1440
                || workingHour.getStartMinute() % 15 != 0
                || workingHour.getEndMinute() % 15 != 0) {

            throw new BookwiseException(
                    "Invalid working hours", HttpStatus.BAD_REQUEST);
        }
    }

    private void checkOverlap(List<WorkingHour> workingHours,
                              WorkingHour workingHour) {

        for (WorkingHour existingHour : workingHours) {

            if (existingHour.getDayOfWeek().equals(workingHour.getDayOfWeek())
                    && existingHour.getStartMinute() < workingHour.getEndMinute()
                    && existingHour.getEndMinute() > workingHour.getStartMinute()) {

                throw new BookwiseException(
                        "Working hours overlap", HttpStatus.CONFLICT);
            }
        }
    }

    private void checkAppointments(Tenant tenant, Long employeeId,
                                   List<WorkingHour> workingHours) {

        List<Appointment> appointments = appointmentRepository
                .findAllByTenantIdAndEmployeeIdAndStatusAndEndAtGreaterThan(
                        tenant.getId(), employeeId,
                        AppointmentStatus.CONFIRMED,
                        OffsetDateTime.now(ZoneOffset.UTC));

        ZoneId zoneId = ZoneId.of(tenant.getTimeZone());

        workingHours.sort(Comparator.comparing(WorkingHour::getStartMinute));

        for (Appointment appointment : appointments) {

            if (!fitsWorkingHours(appointment, workingHours, zoneId)) {

                throw new BookwiseException(
                        "Change conflicts with existing appointments",
                        HttpStatus.CONFLICT);
            }
        }
    }

    private boolean fitsWorkingHours(Appointment appointment,
                                     List<WorkingHour> workingHours,
                                     ZoneId zoneId) {

        Instant start = appointment.getStartAt().toInstant();
        Instant end = appointment.getEndAt().toInstant();

        LocalDate date = start.atZone(zoneId).toLocalDate();

        while (start.isBefore(end)) {

            ZoneOffset offset = zoneId.getRules().getOffset(start);

            ZoneOffsetTransition transition =
                    zoneId.getRules().nextTransition(start);

            Instant segmentEnd = end;

            if (transition != null
                    && transition.getInstant().isBefore(end)) {

                segmentEnd = transition.getInstant();
            }

            LocalDateTime localStart =
                    LocalDateTime.ofInstant(start, offset);

            LocalDateTime localEnd =
                    LocalDateTime.ofInstant(segmentEnd, offset);

            if (!localStart.toLocalDate().equals(date)
                    || localEnd.isAfter(date.plusDays(1).atStartOfDay())) {

                return false;
            }

            if (!isCovered(localStart, localEnd, date, workingHours)) {
                return false;
            }

            start = segmentEnd;
        }

        return true;
    }

    private boolean isCovered(LocalDateTime start, LocalDateTime end,
                              LocalDate date, List<WorkingHour> workingHours) {

        LocalDateTime coveredUntil = start;

        for (WorkingHour workingHour : workingHours) {

            if (workingHour.getDayOfWeek() != date.getDayOfWeek().getValue()) {
                continue;
            }

            LocalDateTime hourStart = date.atStartOfDay()
                    .plusMinutes(workingHour.getStartMinute());

            LocalDateTime hourEnd = date.atStartOfDay()
                    .plusMinutes(workingHour.getEndMinute());

            if (!hourEnd.isAfter(coveredUntil)) {
                continue;
            }

            if (hourStart.isAfter(coveredUntil)) {
                return false;
            }

            coveredUntil = hourEnd;

            if (!coveredUntil.isBefore(end)) {
                return true;
            }
        }

        return false;
    }
}