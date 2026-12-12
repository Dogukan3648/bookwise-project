package com.bookwise.api.service;

import com.bookwise.api.entity.*;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private TenantService tenantService;
    private UserService userService;
    private EmployeeRepository employeeRepository;
    private BookableServiceRepository bookableServiceRepository;
    private EmployeeServiceAssignmentRepository employeeServiceAssignmentRepository;
    private WorkingHourRepository workingHourRepository;
    private TimeOffRepository timeOffRepository;
    private AppointmentRepository appointmentRepository;

    @Autowired
    public AvailabilityServiceImpl(
            TenantService tenantService,
            UserService userService,
            EmployeeRepository employeeRepository,
            BookableServiceRepository bookableServiceRepository,
            EmployeeServiceAssignmentRepository employeeServiceAssignmentRepository,
            WorkingHourRepository workingHourRepository,
            TimeOffRepository timeOffRepository,
            AppointmentRepository appointmentRepository) {

        this.tenantService = tenantService;
        this.userService = userService;
        this.employeeRepository = employeeRepository;
        this.bookableServiceRepository = bookableServiceRepository;
        this.employeeServiceAssignmentRepository = employeeServiceAssignmentRepository;
        this.workingHourRepository = workingHourRepository;
        this.timeOffRepository = timeOffRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OffsetDateTime> findAvailableSlots(
            String slug, Long serviceId, Long employeeId, LocalDate date) {

        if (date == null || serviceId == null || employeeId == null) {
            throw new BookwiseException(
                    "Invalid availability request", HttpStatus.BAD_REQUEST);
        }

        Tenant tenant = tenantService.findBySlug(slug);
        Long tenantId = tenant.getId();

        Employee employee = employeeRepository
                .findByTenantIdAndId(tenantId, employeeId)
                .filter(Employee::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Employee not found", HttpStatus.NOT_FOUND));

        if (!employee.getMembership().isActive()) {
            throw new BookwiseException(
                    "Employee membership is inactive", HttpStatus.CONFLICT);
        }

        userService.findById(employee.getMembership().getUser().getId());

        BookableService service = bookableServiceRepository
                .findByTenantIdAndId(tenantId, serviceId)
                .filter(BookableService::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Service not found", HttpStatus.NOT_FOUND));

        employeeServiceAssignmentRepository
                .findByTenantIdAndEmployeeIdAndServiceId(
                        tenantId, employeeId, serviceId)
                .filter(EmployeeServiceAssignment::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Employee is not assigned to this service",
                        HttpStatus.CONFLICT));

        ZoneId zoneId = ZoneId.of(tenant.getTimeZone());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (date.isBefore(now.atZoneSameInstant(zoneId).toLocalDate())) {
            return List.of();
        }

        short dayOfWeek = (short) date.getDayOfWeek().getValue();

        List<WorkingHour> workingHours = workingHourRepository
                .findAllByTenantIdAndEmployeeIdAndDayOfWeekOrderByStartMinuteAsc(
                        tenantId, employeeId, dayOfWeek);

        if (workingHours.isEmpty()) {
            return List.of();
        }

        int duration = service.getDurationMinutes();

        List<OffsetDateTime> candidates = new ArrayList<>();

        for (int minute = 0; minute < 1440; minute += 15) {

            LocalDateTime localStart = date.atStartOfDay().plusMinutes(minute);

            for (ZoneOffset offset : zoneId.getRules().getValidOffsets(localStart)) {

                OffsetDateTime start = localStart.atOffset(offset);
                OffsetDateTime end = start.plusMinutes(duration);

                if (start.isAfter(now)
                        && WorkingHourSupport.isWithinWorkingHours(
                        start, end, zoneId, workingHours)) {

                    candidates.add(start);
                }
            }
        }

        if (candidates.isEmpty()) {
            return List.of();
        }

        candidates.sort(Comparator.comparing(OffsetDateTime::toInstant));

        OffsetDateTime rangeStart = candidates.get(0);

        OffsetDateTime rangeEnd = candidates
                .get(candidates.size() - 1).plusMinutes(duration);

        List<TimeOff> timeOffs = timeOffRepository
                .findAllByTenantIdAndEmployeeIdAndStartAtLessThanAndEndAtGreaterThan(
                        tenantId, employeeId, rangeEnd, rangeStart);

        List<Appointment> appointments = appointmentRepository
                .findOverlappingAppointments(
                        tenantId, employeeId, rangeStart, rangeEnd);

        List<OffsetDateTime> availableSlots = new ArrayList<>();

        for (OffsetDateTime start : candidates) {

            OffsetDateTime end = start.plusMinutes(duration);

            boolean hasTimeOff = timeOffs.stream()
                    .anyMatch(timeOff ->
                            start.isBefore(timeOff.getEndAt())
                                    && end.isAfter(timeOff.getStartAt()));

            boolean hasAppointment = appointments.stream()
                    .anyMatch(appointment ->
                            start.isBefore(appointment.getEndAt())
                                    && end.isAfter(appointment.getStartAt()));

            if (!hasTimeOff && !hasAppointment) {
                availableSlots.add(start);
            }
        }

        return availableSlots;
    }
}