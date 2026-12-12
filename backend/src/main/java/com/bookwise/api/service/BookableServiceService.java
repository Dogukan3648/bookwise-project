package com.bookwise.api.service;

import com.bookwise.api.entity.BookableService;

import java.util.List;

public interface BookableServiceService {
    BookableService save(Long tenantId,Long userId,BookableService service);

    BookableService findById(Long tenantId,Long userId,Long serviceId);

    List<BookableService> findAllActiveByTenantSlug(String slug);

    List<BookableService> findAll(Long tenantId,Long userId);

    BookableService update(Long tenantId,Long userId,Long serviceId,BookableService service);

    void delete(Long tenantId,Long userId,Long serviceId);
}
