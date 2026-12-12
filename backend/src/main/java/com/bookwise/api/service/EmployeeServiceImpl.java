package com.bookwise.api.service;

import com.bookwise.api.entity.Employee;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.enums.TenantRole;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.AppointmentRepository;
import com.bookwise.api.repository.EmployeeRepository;
import com.bookwise.api.repository.TenantMembershipRepository;
import com.bookwise.api.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService{
    private EmployeeRepository employeeRepository;
    private TenantRepository tenantRepository;
    private TenantMembershipRepository tenantMembershipRepository;
    private AppointmentRepository appointmentRepository;
    private TenantService tenantService;
    private UserService userService;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository,TenantRepository tenantRepository,TenantMembershipRepository tenantMembershipRepository,
                               AppointmentRepository appointmentRepository,TenantService tenantService,UserService userService){
        this.employeeRepository = employeeRepository;
        this.tenantRepository = tenantRepository;
        this.tenantMembershipRepository = tenantMembershipRepository;
        this.appointmentRepository = appointmentRepository;
        this.tenantService = tenantService;
        this.userService = userService;
    }

    @Override
    @Transactional
    public Employee save(Long tenantId, Long userId, Long membershipId, Employee employee) {
        Tenant tenant = getTenantForUpdate(tenantId,userId);

        validateEmployee(employee);

        TenantMembership membership = tenantMembershipRepository.findByTenantIdAndId(tenantId,membershipId)
                .orElseThrow(() -> new BookwiseException("Membership not found",HttpStatus.NOT_FOUND));

        if (!membership.isActive()){
            throw new BookwiseException("Membership is inactive",HttpStatus.CONFLICT);
        }
        userService.findById(membership.getUser().getId());

        Employee existingEmployee = employeeRepository.findByTenantIdAndMembershipId(tenantId,membershipId).orElse(null);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (existingEmployee != null){
            if (existingEmployee.isActive()){
                throw new BookwiseException("Employee already exists",HttpStatus.CONFLICT);
            }
            existingEmployee.setDisplayName(employee.getDisplayName());
            existingEmployee.setBio(employee.getBio());
            existingEmployee.setActive(true);
            existingEmployee.setUpdatedAt(now);

            return employeeRepository.save(existingEmployee);
        }
        Employee newEmployee = new Employee();

        newEmployee.setTenant(tenant);
        newEmployee.setMembership(membership);
        newEmployee.setDisplayName(employee.getDisplayName());
        newEmployee.setBio(employee.getBio());
        newEmployee.setActive(true);
        newEmployee.setCreatedAt(now);
        newEmployee.setUpdatedAt(now);

        return employeeRepository.save(newEmployee);
    }

    @Override
    public Employee findById(Long tenantId, Long userId, Long employeeId) {
        userService.findById(userId);

        tenantRepository.findById(tenantId).filter(Tenant::isActive).orElseThrow(() -> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));

        TenantMembership membership = tenantMembershipRepository.findByTenantIdAndUserIdAndActiveTrue(tenantId,userId)
                .orElseThrow(() -> new BookwiseException("Membership not found",HttpStatus.FORBIDDEN));

        Employee employee = getEmployee(tenantId,employeeId);

        if (membership.getRole() != TenantRole.ADMIN
                && !employee.getMembership().getId().equals(membership.getId())) {
            throw new BookwiseException(
                    "Access denied", HttpStatus.FORBIDDEN);
        }
        return employee;
    }

    @Override
    public List<Employee> findAll(Long tenantId, Long userId) {
        tenantService.findById(tenantId,userId);

        return employeeRepository.findAllByTenantId(tenantId);
    }

    @Override
    public List<Employee> findActiveEmployeesByServiceId(String slug, Long serviceId) {
        Tenant tenant = tenantService.findBySlug(slug);

        return employeeRepository.findActiveEmployeesByServiceId(tenant.getId(),serviceId);
    }

    @Override
    @Transactional
    public Employee update(Long tenantId, Long userId, Long employeeId, Employee employee) {
        getTenantForUpdate(tenantId,userId);

        Employee existingEmployee = getEmployee(tenantId,employeeId);

        validateEmployee(employee);

        existingEmployee.setDisplayName(employee.getDisplayName());
        existingEmployee.setBio(employee.getBio());
        existingEmployee.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return employeeRepository.save(existingEmployee);
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long employeeId) {
        getTenantForUpdate(tenantId,userId);

        Employee employee = getEmployee(tenantId,employeeId);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (appointmentRepository.existsByTenantIdAndEmployeeIdAndStatusAndEndAtGreaterThan(tenantId,employeeId, AppointmentStatus.CONFIRMED,now)){
            throw new BookwiseException("Employee has ongoing or upcoming appointments",HttpStatus.CONFLICT);
        }
        employee.setActive(false);
        employee.setUpdatedAt(now);
        employeeRepository.save(employee);
    }

    private Employee getEmployee(Long tenantId,Long employeeId){
        return employeeRepository.findByTenantIdAndId(tenantId,employeeId)
                .orElseThrow(() -> new BookwiseException("Employee not found", HttpStatus.NOT_FOUND));
    }
    private Tenant getTenantForUpdate(Long tenantId,Long userId){
        Tenant tenant = tenantRepository.findByIdForUpdate(tenantId).filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));

        tenantService.findById(tenantId,userId);

        return tenant;
    }
    private void validateEmployee(Employee employee){
        if (employee == null || employee.getDisplayName() == null || employee.getDisplayName().isBlank()
                || employee.getDisplayName().trim().length() > 120){
            throw new BookwiseException("Invalid display name",HttpStatus.BAD_REQUEST);
        }
        employee.setDisplayName(employee.getDisplayName().trim());
    }
}
