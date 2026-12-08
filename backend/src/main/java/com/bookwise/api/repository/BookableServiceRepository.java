package com.bookwise.api.repository;

import com.bookwise.api.entity.BookableService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookableServiceRepository extends JpaRepository<BookableService,Long> {
    Optional<BookableService> findByTenantIdAndId(Long tenantId,Long id);
    Optional<BookableService> findByTenantIdAndIdAndActiveTrue(Long tenantId,Long id);
    List<BookableService> findAllByTenantId(Long tenantId);
    List<BookableService> findAllByTenantIdAndActiveTrue(Long tenantId);
}
