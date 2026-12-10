package com.bookwise.api.service;

import com.bookwise.api.entity.BookableService;
import com.bookwise.api.entity.Employee;
import com.bookwise.api.entity.EmployeeServiceAssignment;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class EmployeeServiceAssignmentServiceImpl implements EmployeeServiceAssignmentService {

    private EmployeeServiceAssignmentRepository employeeServiceAssignmentRepository;
    private EmployeeRepository employeeRepository;
    private BookableServiceRepository bookableServiceRepository;
    private TenantRepository tenantRepository;
    private AppointmentRepository appointmentRepository;
    private TenantService tenantService;
    private UserService userService;

    @Autowired
    public EmployeeServiceAssignmentServiceImpl(
            EmployeeServiceAssignmentRepository employeeServiceAssignmentRepository,
            EmployeeRepository employeeRepository,
            BookableServiceRepository bookableServiceRepository,
            TenantRepository tenantRepository,
            AppointmentRepository appointmentRepository,
            TenantService tenantService,
            UserService userService) {

        this.employeeServiceAssignmentRepository = employeeServiceAssignmentRepository;
        this.employeeRepository = employeeRepository;
        this.bookableServiceRepository = bookableServiceRepository;
        this.tenantRepository = tenantRepository;
        this.appointmentRepository = appointmentRepository;
        this.tenantService = tenantService;
        this.userService = userService;
    }

    @Override
    @Transactional
    public EmployeeServiceAssignment save(Long tenantId, Long userId, Long employeeId, Long serviceId) {

        Tenant tenant = getTenantForUpdate(tenantId, userId);

        Employee employee = getEmployee(tenantId, employeeId);

        BookableService service = getService(tenantId, serviceId);

        if (!employee.isActive() || !employee.getMembership().isActive()) {
            throw new BookwiseException("Employee is inactive", HttpStatus.CONFLICT);
        }

        userService.findById(employee.getMembership().getUser().getId());

        if (!service.isActive()) {
            throw new BookwiseException("Service is inactive", HttpStatus.CONFLICT);
        }

        EmployeeServiceAssignment assignment = employeeServiceAssignmentRepository
                .findByTenantIdAndEmployeeIdAndServiceId(tenantId, employeeId, serviceId)
                .orElse(null);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (assignment != null) {
            if (assignment.isActive()) {
                throw new BookwiseException("Assignment already exists", HttpStatus.CONFLICT);
            }

            assignment.setActive(true);
            assignment.setUpdatedAt(now);

            return employeeServiceAssignmentRepository.save(assignment);
        }

        EmployeeServiceAssignment newAssignment = new EmployeeServiceAssignment();

        newAssignment.setTenant(tenant);
        newAssignment.setEmployee(employee);
        newAssignment.setService(service);
        newAssignment.setActive(true);
        newAssignment.setCreatedAt(now);
        newAssignment.setUpdatedAt(now);

        return employeeServiceAssignmentRepository.save(newAssignment);
    }

    @Override
    public List<EmployeeServiceAssignment> findAllByEmployeeId(Long tenantId, Long userId, Long employeeId) {

        tenantService.findById(tenantId, userId);

        getEmployee(tenantId, employeeId);

        return employeeServiceAssignmentRepository
                .findAllByTenantIdAndEmployeeIdAndActiveTrue(tenantId, employeeId);
    }

    @Override
    public List<EmployeeServiceAssignment> findAllByServiceId(Long tenantId, Long userId, Long serviceId) {

        tenantService.findById(tenantId, userId);

        getService(tenantId, serviceId);

        return employeeServiceAssignmentRepository
                .findAllByTenantIdAndServiceIdAndActiveTrue(tenantId, serviceId);
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long employeeId, Long serviceId) {

        getTenantForUpdate(tenantId, userId);

        EmployeeServiceAssignment assignment = employeeServiceAssignmentRepository
                .findByTenantIdAndEmployeeIdAndServiceId(tenantId, employeeId, serviceId)
                .orElseThrow(() -> new BookwiseException("Assignment not found", HttpStatus.NOT_FOUND));

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (appointmentRepository
                .existsByTenantIdAndEmployeeIdAndServiceIdAndStatusAndEndAtGreaterThan(
                        tenantId, employeeId, serviceId,
                        AppointmentStatus.CONFIRMED, now)) {

            throw new BookwiseException(
                    "Assignment has ongoing or upcoming appointments",
                    HttpStatus.CONFLICT);
        }

        assignment.setActive(false);
        assignment.setUpdatedAt(now);

        employeeServiceAssignmentRepository.save(assignment);
    }

    private Employee getEmployee(Long tenantId, Long employeeId) {

        return employeeRepository.findByTenantIdAndId(tenantId, employeeId)
                .orElseThrow(() -> new BookwiseException("Employee not found", HttpStatus.NOT_FOUND));
    }

    private BookableService getService(Long tenantId, Long serviceId) {

        return bookableServiceRepository.findByTenantIdAndId(tenantId, serviceId)
                .orElseThrow(() -> new BookwiseException("Service not found", HttpStatus.NOT_FOUND));
    }

    private Tenant getTenantForUpdate(Long tenantId, Long userId) {

        Tenant tenant = tenantRepository.findByIdForUpdate(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException("Tenant not found", HttpStatus.NOT_FOUND));

        tenantService.findById(tenantId, userId);

        return tenant;
    }
}