package com.bookwise.api.service;

import com.bookwise.api.entity.Tenant;

import java.util.List;

public interface TenantService {
    Tenant save(Long userId,Tenant tenant);

    Tenant findById(Long tenantId,Long userId);

    Tenant findBySlug(String slug);

    List<Tenant> findAll();

    Tenant update(Long tenantId,Long userId,Tenant tenant);

    void delete(Long tenantId,Long userId);
}
