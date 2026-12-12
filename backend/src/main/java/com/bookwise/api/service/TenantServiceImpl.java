package com.bookwise.api.service;

import com.bookwise.api.entity.Tenant;
import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.entity.User;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.enums.TenantRole;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.AppointmentRepository;
import com.bookwise.api.repository.TenantMembershipRepository;
import com.bookwise.api.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

@Service
public class TenantServiceImpl implements TenantService{
    private TenantRepository tenantRepository;
    private TenantMembershipRepository tenantMembershipRepository;
    private AppointmentRepository appointmentRepository;
    private UserService userService;

    @Autowired
    public TenantServiceImpl(TenantRepository tenantRepository,TenantMembershipRepository tenantMembershipRepository,
                             AppointmentRepository appointmentRepository,UserService userService){
        this.tenantRepository = tenantRepository;
        this.tenantMembershipRepository = tenantMembershipRepository;
        this.userService = userService;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public Tenant save(Long userId, Tenant tenant) {
        User user = userService.findById(userId);

        if (tenant == null || tenant.getId() != null){
            throw new BookwiseException("Invalid tenant data",HttpStatus.BAD_REQUEST);
        }
        validateTenant(tenant);

        if (tenantRepository.existsBySlug(tenant.getSlug())){
            throw new BookwiseException("Slug already exists",HttpStatus.CONFLICT);
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        tenant.setActive(true);
        tenant.setCreatedAt(now);
        tenant.setUpdatedAt(now);

        Tenant savedTenant = tenantRepository.save(tenant);

        TenantMembership membership = new TenantMembership();

        membership.setTenant(savedTenant);
        membership.setUser(user);
        membership.setRole(TenantRole.ADMIN);
        membership.setActive(true);
        membership.setCreatedAt(now);
        membership.setUpdatedAt(now);

        tenantMembershipRepository.save(membership);

        return savedTenant;

    }

    @Override
    public Tenant findById(Long tenantId, Long userId) {
        checkAdmin(tenantId,userId);

        return tenantRepository.findById(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));
    }

    @Override
    public Tenant findBySlug(String slug) {
        return tenantRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));
    }

    @Override
    public List<Tenant> findAll() {
        return tenantRepository.findAllByActiveTrue();
    }

    @Override
    @Transactional
    public Tenant update(Long tenantId, Long userId, Tenant tenant) {
        Tenant existingTenant = tenantRepository.findByIdForUpdate(tenantId).filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));

        checkAdmin(tenantId,userId);

        validateTenant(tenant);

        if (!existingTenant.getSlug().equals(tenant.getSlug()) &&
                tenantRepository.existsBySlug(tenant.getSlug())){
            throw new BookwiseException("Slug already exists",HttpStatus.CONFLICT);
        }
        if (!existingTenant.getTimeZone().equals(tenant.getTimeZone())
                && appointmentRepository.existsByTenantId(tenantId)) {
            throw new BookwiseException("Time zone cannot be changed after bookings exist",HttpStatus.CONFLICT);
        }
        existingTenant.setName(tenant.getName());
        existingTenant.setSlug(tenant.getSlug());
        existingTenant.setDescription(tenant.getDescription());
        existingTenant.setAddress(tenant.getAddress());
        existingTenant.setTimeZone(tenant.getTimeZone());
        existingTenant.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return tenantRepository.save(existingTenant);
    }
    @Override
    @Transactional
    public void delete(Long tenantId, Long userId) {

        Tenant tenant = tenantRepository.findByIdForUpdate(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException(
                        "Tenant not found", HttpStatus.NOT_FOUND));

        checkAdmin(tenantId, userId);

        if (appointmentRepository.existsByTenantIdAndStatus(
                tenantId, AppointmentStatus.CONFIRMED)) {

            throw new BookwiseException(
                    "Tenant has unresolved appointments",
                    HttpStatus.CONFLICT);
        }

        tenant.setActive(false);
        tenant.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        tenantRepository.save(tenant);
    }
    private void checkAdmin(Long tenantId,Long userId){
        userService.findById(userId);

        TenantMembership membership = tenantMembershipRepository.findByTenantIdAndUserIdAndActiveTrue(tenantId,userId)
                .orElseThrow(() -> new BookwiseException("Membership not found", HttpStatus.FORBIDDEN));

        if (membership.getRole() != TenantRole.ADMIN){
            throw new BookwiseException("Admin access required",HttpStatus.FORBIDDEN);
        }
    }

    private void validateTenant(Tenant tenant){
        if (tenant == null || tenant.getName() == null || tenant.getName().isBlank()
        || tenant.getName().trim().length() > 150){
            throw new BookwiseException("Invalid tenant name",HttpStatus.BAD_REQUEST);
        }
        if (tenant.getSlug() == null || tenant.getSlug().isBlank()){
            throw new BookwiseException("Invalid slug",HttpStatus.BAD_REQUEST);
        }
        tenant.setName(tenant.getName().trim());
        tenant.setSlug(tenant.getSlug().trim().toLowerCase(Locale.ROOT));

        if (tenant.getSlug().length() > 160
                || !tenant.getSlug().matches("[a-z0-9]+(-[a-z0-9]+)*")) {
            throw new BookwiseException("Invalid slug", HttpStatus.BAD_REQUEST);
        }

        if (tenant.getAddress() != null && tenant.getAddress().length() > 500){
            throw new BookwiseException("Invalid address",HttpStatus.BAD_REQUEST);
        }
        if (tenant.getTimeZone() == null || tenant.getTimeZone().length() > 100
        || !ZoneId.getAvailableZoneIds().contains(tenant.getTimeZone())){
            throw new BookwiseException("Invalid time zone",HttpStatus.BAD_REQUEST);
        }
    }
}
