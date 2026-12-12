package com.bookwise.api.service;


import com.bookwise.api.entity.BookableService;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.BookableServiceRepository;
import com.bookwise.api.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class BookableServiceServiceImpl implements BookableServiceService{
    private BookableServiceRepository bookableServiceRepository;
    private TenantRepository tenantRepository;
    private TenantService tenantService;

    @Autowired
    public BookableServiceServiceImpl(BookableServiceRepository bookableServiceRepository,TenantRepository tenantRepository,TenantService tenantService){
        this.bookableServiceRepository = bookableServiceRepository;
        this.tenantRepository = tenantRepository;
        this.tenantService = tenantService;
    }

    @Override
    @Transactional
    public BookableService save(Long tenantId, Long userId, BookableService service) {
        Tenant tenant = getTenantForUpdate(tenantId,userId);

        validateService(service);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        BookableService newService = new BookableService();

        newService.setTenant(tenant);
        newService.setName(service.getName());
        newService.setDurationMinutes(service.getDurationMinutes());
        newService.setDescription(service.getDescription());
        newService.setPrice(service.getPrice());
        newService.setActive(true);
        newService.setCreatedAt(now);
        newService.setUpdatedAt(now);

        return bookableServiceRepository.save(newService);
    }

    @Override
    public BookableService findById(Long tenantId, Long userId, Long serviceId) {
        tenantService.findById(tenantId,userId);

        return getService(tenantId,serviceId);
    }

    @Override
    public List<BookableService> findAllActiveByTenantSlug(String slug) {
        Tenant tenant = tenantService.findBySlug(slug);

        return bookableServiceRepository.findAllByTenantIdAndActiveTrue(tenant.getId());
    }

    @Override
    public List<BookableService> findAll(Long tenantId, Long userId) {
       tenantService.findById(tenantId,userId);

       return bookableServiceRepository.findAllByTenantId(tenantId);
    }

    @Override
    @Transactional
    public BookableService update(Long tenantId, Long userId, Long serviceId, BookableService service) {
        getTenantForUpdate(tenantId,userId);

        BookableService existingService = getService(tenantId,serviceId);
        validateService(service);

        existingService.setName(service.getName());
        existingService.setDescription(service.getDescription());
        existingService.setDurationMinutes(service.getDurationMinutes());
        existingService.setPrice(service.getPrice());
        existingService.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return bookableServiceRepository.save(existingService);
    }

    @Override
    @Transactional
    public void delete(Long tenantId, Long userId, Long serviceId) {
        getTenantForUpdate(tenantId,userId);

        BookableService service = getService(tenantId,serviceId);

        service.setActive(false);
        service.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        bookableServiceRepository.save(service);

    }

    private BookableService getService(Long tenantId,Long serviceId){
        return bookableServiceRepository.findByTenantIdAndId(tenantId,serviceId)
                .orElseThrow(()-> new BookwiseException("Service not found", HttpStatus.NOT_FOUND));
    }
    private Tenant getTenantForUpdate(Long tenantId,Long userId){
        Tenant tenant = tenantRepository.findByIdForUpdate(tenantId)
                .filter(Tenant::isActive)
                .orElseThrow(()-> new BookwiseException("Tenant not found",HttpStatus.NOT_FOUND));

        tenantService.findById(tenantId,userId);

        return tenant;
    }
    private void validateService(BookableService service){
        if (service == null || service.getName() == null || service.getName().isBlank()
                ||service.getName().trim().length() > 150){
            throw new BookwiseException("Invalid service name",HttpStatus.BAD_REQUEST);
        }
        if (service.getDurationMinutes() == null || service.getDurationMinutes() <= 0 || service.getDurationMinutes() >1440 ||
                service.getDurationMinutes() %15 != 0){
            throw new BookwiseException("Invalid service duration",HttpStatus.BAD_REQUEST);
        }
        if (service.getPrice() == null || service.getPrice().compareTo(BigDecimal.ZERO) < 0 || service.getPrice().stripTrailingZeros().scale() > 2
                || service.getPrice().compareTo(new BigDecimal("9999999999.99")) > 0){
            throw new BookwiseException("Invalid service price",HttpStatus.BAD_REQUEST);
        }
        service.setName(service.getName().trim());
    }
}
