package com.bookwise.api.repository;

import com.bookwise.api.entity.TenantInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TenantInvitationRepository extends JpaRepository<TenantInvitation, Long> {

    Optional<TenantInvitation> findByTokenHash(String tokenHash);

    Optional<TenantInvitation> findByTenantIdAndId(Long tenantId, Long id);

    List<TenantInvitation> findAllByTenantIdAndInvitedUserIdAndAcceptedAtIsNullAndRevokedAtIsNullAndExpiresAtGreaterThan
            (Long tenantId, Long invitedUserId, OffsetDateTime now);

    List<TenantInvitation> findAllByTenantIdAndInvitedByMembershipIdAndAcceptedAtIsNullAndRevokedAtIsNullAndExpiresAtGreaterThan(
            Long tenantId, Long membershipId, OffsetDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ti FROM TenantInvitation ti WHERE ti.tenant.id = :tenantId AND ti.id = :id")
    Optional<TenantInvitation> findByIdForUpdate(@Param("tenantId") Long tenantId,
                                                 @Param("id") Long id);

    @Query("SELECT ti.tenant.id FROM TenantInvitation ti WHERE ti.tokenHash = :tokenHash")
    Optional<Long> findTenantIdByTokenHash(@Param("tokenHash") String tokenHash);
}