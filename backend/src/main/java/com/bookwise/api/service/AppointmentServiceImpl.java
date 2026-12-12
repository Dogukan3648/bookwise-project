package com.bookwise.api.service;

import com.bookwise.api.entity.*;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.enums.TenantRole;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.zone.ZoneOffsetTransition;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private AppointmentRepository appointmentRepository;
    private TenantRepository tenantRepository;
    private TenantMembershipRepository tenantMembershipRepository;
    private EmployeeRepository employeeRepository;
    private BookableServiceRepository bookableServiceRepository;
    private EmployeeServiceAssignmentRepository employeeServiceAssignmentRepository;
    private WorkingHourRepository workingHourRepository;
    private TimeOffRepository timeOffRepository;
    private TenantService tenantService;
    private UserService userService;

    @Autowired
    public AppointmentServiceImpl(
            AppointmentRepository appointmentRepository,
            TenantRepository tenantRepository,
            TenantMembershipRepository tenantMembershipRepository,
            EmployeeRepository employeeRepository,
            BookableServiceRepository bookableServiceRepository,
            EmployeeServiceAssignmentRepository employeeServiceAssignmentRepository,
            WorkingHourRepository workingHourRepository,
            TimeOffRepository timeOffRepository,
            TenantService tenantService,
            UserService userService) {

        this.appointmentRepository = appointmentRepository;
        this.tenantRepository = tenantRepository;
        this.tenantMembershipRepository = tenantMembershipRepository;
        this.employeeRepository = employeeRepository;
        this.bookableServiceRepository = bookableServiceRepository;
        this.employeeServiceAssignmentRepository = employeeServiceAssignmentRepository;
        this.workingHourRepository = workingHourRepository;
        this.timeOffRepository = timeOffRepository;
        this.tenantService = tenantService;
        this.userService = userService;
    }

    @Override
    @Transactional
    public Appointment save(Long tenantId, Long userId,
                            Long employeeId, Long serviceId,
                            OffsetDateTime startAt) {

        Tenant tenant = getTenantForUpdate(tenantId);
        User customer = userService.findById(userId);

        Employee employee = getEmployee(tenantId, employeeId);
        BookableService service = getService(tenantId, serviceId);

        if (!employee.isActive() || !employee.getMembership().isActive()) {
            throw new BookwiseException(
                    "Employee is inactive", HttpStatus.CONFLICT);
        }

        userService.findById(employee.getMembership().getUser().getId());

        if (!service.isActive()) {
            throw new BookwiseException(
                    "Service is inactive", HttpStatus.CONFLICT);
        }

        checkAssignment(tenantId, employeeId, serviceId);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        ZoneId zoneId = ZoneId.of(tenant.getTimeZone());

        validateStartAt(startAt, now, zoneId);

        startAt = startAt.withOffsetSameInstant(ZoneOffset.UTC);

        OffsetDateTime endAt =
                startAt.plusMinutes(service.getDurationMinutes());

        checkWorkingHours(
                tenantId, employeeId, startAt, endAt, zoneId);

        checkTimeOffs(
                tenantId, employeeId, startAt, endAt);

        checkOverlap(
                tenantId, employeeId, startAt, endAt);

        Appointment appointment = new Appointment();

        appointment.setTenant(tenant);
        appointment.setCustomer(customer);
        appointment.setEmployee(employee);
        appointment.setService(service);
        appointment.setStartAt(startAt);
        appointment.setEndAt(endAt);
        appointment.setStatus(AppointmentStatus.CONFIRMED);

        appointment.setServiceNameSnapshot(service.getName());
        appointment.setDurationMinutesSnapshot(service.getDurationMinutes());
        appointment.setPriceSnapshot(service.getPrice());

        appointment.setCreatedAt(now);
        appointment.setUpdatedAt(now);

        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public Appointment findById(Long tenantId, Long userId,
                                Long appointmentId) {

        userService.findById(userId);

        Appointment appointment = getAppointment(tenantId, appointmentId);

        if (appointment.getCustomer().getId().equals(userId)) {
            return appointment;
        }

        if (!appointment.getTenant().isActive()) {
            throw new BookwiseException(
                    "Tenant is inactive", HttpStatus.FORBIDDEN);
        }

        checkStaffAccess(
                tenantId, userId, appointment.getEmployee());

        return appointment;
    }

    @Override
    public List<Appointment> findAllByCustomerId(Long userId) {

        userService.findById(userId);

        return appointmentRepository
                .findAllByCustomerIdOrderByStartAtDesc(userId);
    }

    @Override
    public List<Appointment> findAllByTenantId(Long tenantId,
                                               Long userId) {

        tenantService.findById(tenantId, userId);

        return appointmentRepository
                .findAllByTenantIdOrderByStartAtAsc(tenantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> findAllByEmployeeId(
            Long tenantId, Long userId, Long employeeId) {

        userService.findById(userId);

        tenantRepository.findById(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Tenant not found", HttpStatus.NOT_FOUND));

        Employee employee = getEmployee(tenantId, employeeId);

        checkStaffAccess(tenantId, userId, employee);

        return appointmentRepository
                .findAllByTenantIdAndEmployeeIdOrderByStartAtAsc(
                        tenantId, employeeId);
    }

    @Override
    @Transactional
    public Appointment cancel(Long tenantId, Long userId,
                              Long appointmentId) {

        getTenantForUpdate(tenantId);

        User user = userService.findById(userId);

        Appointment appointment =
                getAppointmentForUpdate(tenantId, appointmentId);

        boolean isCustomer =
                appointment.getCustomer().getId().equals(userId);

        if (!isCustomer) {

            TenantMembership membership = tenantMembershipRepository
                    .findByTenantIdAndUserIdAndActiveTrue(tenantId, userId)
                    .orElseThrow(() -> new BookwiseException(
                            "Access denied", HttpStatus.FORBIDDEN));

            if (membership.getRole() != TenantRole.ADMIN) {
                throw new BookwiseException(
                        "Access denied", HttpStatus.FORBIDDEN);
            }
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BookwiseException(
                    "Appointment cannot be cancelled",
                    HttpStatus.CONFLICT);
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (!appointment.getStartAt().isAfter(now)) {
            throw new BookwiseException(
                    "Appointment has already started",
                    HttpStatus.CONFLICT);
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(now);
        appointment.setCancelledByUser(user);
        appointment.setUpdatedAt(now);

        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment updateStatus(Long tenantId, Long userId,
                                    Long appointmentId,
                                    AppointmentStatus status) {

        getTenantForUpdate(tenantId);

        userService.findById(userId);

        Appointment appointment =
                getAppointmentForUpdate(tenantId, appointmentId);

        checkStaffAccess(
                tenantId, userId, appointment.getEmployee());

        if (status != AppointmentStatus.COMPLETED
                && status != AppointmentStatus.NO_SHOW) {

            throw new BookwiseException(
                    "Invalid appointment status",
                    HttpStatus.BAD_REQUEST);
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BookwiseException(
                    "Appointment status cannot be changed",
                    HttpStatus.CONFLICT);
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (appointment.getEndAt().isAfter(now)) {
            throw new BookwiseException(
                    "Appointment has not ended yet",
                    HttpStatus.CONFLICT);
        }

        appointment.setStatus(status);
        appointment.setUpdatedAt(now);

        return appointmentRepository.save(appointment);
    }

    private Appointment getAppointment(Long tenantId, Long appointmentId) {

        return appointmentRepository
                .findByTenantIdAndId(tenantId, appointmentId)
                .orElseThrow(() -> new BookwiseException(
                        "Appointment not found", HttpStatus.NOT_FOUND));
    }

    private Appointment getAppointmentForUpdate(
            Long tenantId, Long appointmentId) {

        return appointmentRepository
                .findByIdForUpdate(tenantId, appointmentId)
                .orElseThrow(() -> new BookwiseException(
                        "Appointment not found", HttpStatus.NOT_FOUND));
    }

    private Tenant getTenantForUpdate(Long tenantId) {

        return tenantRepository.findByIdForUpdate(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Tenant not found", HttpStatus.NOT_FOUND));
    }

    private Employee getEmployee(Long tenantId, Long employeeId) {

        return employeeRepository
                .findByTenantIdAndId(tenantId, employeeId)
                .orElseThrow(() -> new BookwiseException(
                        "Employee not found", HttpStatus.NOT_FOUND));
    }

    private BookableService getService(Long tenantId, Long serviceId) {

        return bookableServiceRepository
                .findByTenantIdAndId(tenantId, serviceId)
                .orElseThrow(() -> new BookwiseException(
                        "Service not found", HttpStatus.NOT_FOUND));
    }

    private void checkStaffAccess(Long tenantId, Long userId,
                                  Employee employee) {

        TenantMembership membership = tenantMembershipRepository
                .findByTenantIdAndUserIdAndActiveTrue(tenantId, userId)
                .orElseThrow(() -> new BookwiseException(
                        "Access denied", HttpStatus.FORBIDDEN));

        if (membership.getRole() != TenantRole.ADMIN
                && !employee.getMembership().getId()
                .equals(membership.getId())) {

            throw new BookwiseException(
                    "Access denied", HttpStatus.FORBIDDEN);
        }
    }

    private void checkAssignment(Long tenantId, Long employeeId,
                                 Long serviceId) {

        employeeServiceAssignmentRepository
                .findByTenantIdAndEmployeeIdAndServiceId(
                        tenantId, employeeId, serviceId)
                .filter(EmployeeServiceAssignment::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Employee is not assigned to this service",
                        HttpStatus.CONFLICT));
    }

    private void validateStartAt(OffsetDateTime startAt,
                                 OffsetDateTime now, ZoneId zoneId) {

        if (startAt == null || !startAt.isAfter(now)) {
            throw new BookwiseException(
                    "Invalid appointment start time",
                    HttpStatus.BAD_REQUEST);
        }

        ZonedDateTime localStart = startAt.atZoneSameInstant(zoneId);

        if (localStart.getMinute() % 15 != 0
                || localStart.getSecond() != 0
                || localStart.getNano() != 0) {

            throw new BookwiseException(
                    "Appointment must start at a 15-minute interval",
                    HttpStatus.BAD_REQUEST);
        }
    }

    private void checkTimeOffs(Long tenantId, Long employeeId,
                               OffsetDateTime startAt,
                               OffsetDateTime endAt) {

        if (!timeOffRepository
                .findAllByTenantIdAndEmployeeIdAndStartAtLessThanAndEndAtGreaterThan(
                        tenantId, employeeId, endAt, startAt)
                .isEmpty()) {

            throw new BookwiseException(
                    "Employee is unavailable during this time",
                    HttpStatus.CONFLICT);
        }
    }

    private void checkOverlap(Long tenantId, Long employeeId,
                              OffsetDateTime startAt,
                              OffsetDateTime endAt) {

        if (!appointmentRepository.findOverlappingAppointments(
                tenantId, employeeId, startAt, endAt).isEmpty()) {

            throw new BookwiseException(
                    "Appointment overlaps with an existing appointment",
                    HttpStatus.CONFLICT);
        }
    }

    private void checkWorkingHours(Long tenantId, Long employeeId,
                                   OffsetDateTime startAt,
                                   OffsetDateTime endAt,
                                   ZoneId zoneId) {

        LocalDate date = startAt.atZoneSameInstant(zoneId).toLocalDate();

        short dayOfWeek = (short) date.getDayOfWeek().getValue();

        List<WorkingHour> workingHours = workingHourRepository
                .findAllByTenantIdAndEmployeeIdAndDayOfWeekOrderByStartMinuteAsc(
                        tenantId, employeeId, dayOfWeek);

        Instant start = startAt.toInstant();
        Instant end = endAt.toInstant();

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
                    || localEnd.isAfter(date.plusDays(1).atStartOfDay())
                    || !isCovered(localStart, localEnd, date, workingHours)) {

                throw new BookwiseException(
                        "Appointment is outside working hours",
                        HttpStatus.CONFLICT);
            }

            start = segmentEnd;
        }
    }

    private boolean isCovered(LocalDateTime start,
                              LocalDateTime end,
                              LocalDate date,
                              List<WorkingHour> workingHours) {

        LocalDateTime coveredUntil = start;

        for (WorkingHour workingHour : workingHours) {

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