package com.bookwise.api.service;

import com.bookwise.api.entity.Employee;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.entity.TenantInvitation;
import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.enums.AppointmentStatus;
import com.bookwise.api.enums.TenantRole;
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
public class TenantMembershipServiceImpl implements TenantMembershipService {
    private TenantMembershipRepository tenantMembershipRepository;
    private TenantRepository tenantRepository;
    private EmployeeRepository employeeRepository;
    private AppointmentRepository appointmentRepository;
    private TenantService tenantService;
    private UserService userService;
    private TenantInvitationRepository tenantInvitationRepository;


    @Autowired
    public TenantMembershipServiceImpl(TenantRepository tenantRepository,TenantMembershipRepository tenantMembershipRepository,
       EmployeeRepository employeeRepository,AppointmentRepository appointmentRepository,
        TenantService tenantService,UserService userService,TenantInvitationRepository tenantInvitationRepository){
        this.tenantMembershipRepository = tenantMembershipRepository;
        this.tenantRepository = tenantRepository;
        this.employeeRepository = employeeRepository;
        this.appointmentRepository = appointmentRepository;
        this.tenantService = tenantService;
        this.userService = userService;
        this.tenantInvitationRepository = tenantInvitationRepository;
    }



    @Override
    public TenantMembership findById(Long tenantId, Long userId, Long membershipId) {
        tenantService.findById(tenantId,userId);

        return tenantMembershipRepository.findByTenantIdAndId(tenantId,membershipId)
                .orElseThrow(() -> new BookwiseException("Membership not found",HttpStatus.NOT_FOUND));
    }

    @Override
    public List<TenantMembership> findAll(Long tenantId, Long userId) {
        tenantService.findById(tenantId,userId);

        return tenantMembershipRepository.findAllByTenantIdAndActiveTrue(tenantId);
    }

    @Override
    public List<TenantMembership> findAllByUserId(Long userId) {
       userService.findById(userId);

       return tenantMembershipRepository.findAllByUserIdAndActiveTrueAndTenantActiveTrue(userId);
    }

    @Override
    @Transactional
    public TenantMembership update(Long tenantId, Long userId,
                                   Long membershipId, TenantRole role) {

        TenantMembership membership = getMembershipForUpdate(
                tenantId, userId, membershipId);

        if (role == null) {
            throw new BookwiseException(
                    "Invalid role", HttpStatus.BAD_REQUEST);
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        if (membership.getRole() == TenantRole.ADMIN
                && role == TenantRole.EMPLOYEE) {

            checkLastAdmin(tenantId, membership);

            revokeIssuedInvitations(tenantId, membershipId, now);
        }

        membership.setRole(role);
        membership.setUpdatedAt(now);

        return tenantMembershipRepository.save(membership);
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long membershipId) {

        TenantMembership membership = getMembershipForUpdate(
                tenantId, userId, membershipId);

        checkLastAdmin(tenantId, membership);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        Employee employee = employeeRepository
                .findByTenantIdAndMembershipId(tenantId, membershipId)
                .orElse(null);

        if (employee != null) {

            if (appointmentRepository
                    .existsByTenantIdAndEmployeeIdAndStatusAndEndAtGreaterThan(
                            tenantId, employee.getId(),
                            AppointmentStatus.CONFIRMED, now)) {

                throw new BookwiseException(
                        "Employee has ongoing or upcoming appointments",
                        HttpStatus.CONFLICT);
            }

            employee.setActive(false);
            employee.setUpdatedAt(now);

            employeeRepository.save(employee);
        }

        membership.setActive(false);
        membership.setUpdatedAt(now);

        tenantMembershipRepository.save(membership);

        List<TenantInvitation> invitations = tenantInvitationRepository
                .findAllByTenantIdAndInvitedUserIdAndAcceptedAtIsNullAndRevokedAtIsNullAndExpiresAtGreaterThan(
                        tenantId, membership.getUser().getId(), now);

        for (TenantInvitation invitation : invitations) {
            invitation.setRevokedAt(now);
        }

        tenantInvitationRepository.saveAll(invitations);

        if (membership.getRole() == TenantRole.ADMIN) {
            revokeIssuedInvitations(tenantId,membershipId,now);
        }
    }

    private TenantMembership getMembershipForUpdate(Long tenantId,Long userId,Long membershipId){
        tenantRepository.findByIdForUpdate(tenantId).filter(Tenant::isActive)
                .orElseThrow(() -> new BookwiseException("Tenant not found", HttpStatus.NOT_FOUND));

        TenantMembership membership = findById(tenantId,userId,membershipId);

        if (!membership.isActive()) {
            throw new BookwiseException("Membership is inactive",HttpStatus.CONFLICT);
        }
        return membership;
    }

    private void checkLastAdmin(Long tenantId,TenantMembership membership){
        if (membership.getRole() == TenantRole.ADMIN &&
                tenantMembershipRepository.countByTenantIdAndRoleAndActiveTrue(tenantId,TenantRole.ADMIN) <= 1){
            throw new BookwiseException("Last admin cannot be removed or demoted",HttpStatus.CONFLICT);
        }
    }
    private void revokeIssuedInvitations(Long tenantId,
                                         Long membershipId,
                                         OffsetDateTime now) {

        List<TenantInvitation> invitations = tenantInvitationRepository
                .findAllByTenantIdAndInvitedByMembershipIdAndAcceptedAtIsNullAndRevokedAtIsNullAndExpiresAtGreaterThan(
                        tenantId, membershipId, now);

        for (TenantInvitation invitation : invitations) {
            invitation.setRevokedAt(now);
        }

        tenantInvitationRepository.saveAll(invitations);
    }
}
