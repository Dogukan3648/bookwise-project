package com.bookwise.api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "employees",uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tenant_id","id"}),
        @UniqueConstraint(columnNames = {"tenant_id","membership_id"})
})
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "display_name",nullable = false,length = 120)
    private String displayName;

    @Column(name = "bio",columnDefinition = "TEXT")
    private String bio;

    @Column(name = "active",nullable = false)
    private boolean active = true;

    @Column(name = "created_at",nullable = false,updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at",nullable = false)
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id",nullable = false)
    private Tenant tenant;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membership_id",nullable = false)
    private TenantMembership membership;
}
