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
@Table(name = "tenants")
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name",nullable = false,length = 150)
    private String name;

    @Column(name = "slug",nullable = false,unique = true,length = 160)
    private String slug;

    @Column(name = "description",columnDefinition = "TEXT")
    private String description;

    @Column(name = "address",length = 500)
    private String address;

    @Column(name = "time_zone",nullable = false,length = 100)
    private String timeZone = "Europe/Istanbul";

    @Column(name = "active",nullable = false)
    private boolean active = true;

    @Column(name = "created_at",nullable = false,updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at",nullable = false)
    private OffsetDateTime updatedAt;
}
