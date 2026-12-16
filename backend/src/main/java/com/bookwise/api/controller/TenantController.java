package com.bookwise.api.controller;

import com.bookwise.api.dto.TenantRequestDto;
import com.bookwise.api.dto.TenantResponseDto;
import com.bookwise.api.entity.Tenant;
import com.bookwise.api.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants")
public class TenantController {
    private TenantService tenantService;

    @Autowired
    public TenantController(TenantService tenantService){
        this.tenantService = tenantService;
    }

    @PostMapping
    public TenantResponseDto save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TenantRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(tenantService.save(userId,toEntity(dto)));
    }
    @GetMapping
    public List<TenantResponseDto> findAll(){
        return tenantService.findAll().stream().map(this::toDto).toList();
    }
    @GetMapping("/{tenantId}")
    public TenantResponseDto findById(@PathVariable Long tenantId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(tenantService.findById(tenantId,userId));
    }

    @GetMapping("/slug/{slug}")
    public TenantResponseDto findBySlug(@PathVariable String slug){
        return toDto(tenantService.findBySlug(slug));
    }
    @PutMapping("/{tenantId}")
    public TenantResponseDto update(@PathVariable Long tenantId,@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody TenantRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(tenantService.update(tenantId,userId,toEntity(dto)));
    }

    @DeleteMapping("/{tenantId}")
    public void  delete(@PathVariable Long tenantId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        tenantService.delete(tenantId,userId);
    }

    private Tenant toEntity(TenantRequestDto dto){
        Tenant tenant = new Tenant();

        tenant.setName(dto.name());
        tenant.setSlug(dto.slug());
        tenant.setDescription(dto.description());
        tenant.setAddress(dto.address());
        tenant.setTimeZone(dto.timeZone());

        return tenant;
    }

    private TenantResponseDto toDto(Tenant tenant){
        return new TenantResponseDto(
                tenant.getId(),
                tenant.getName(),
                tenant.getSlug(),
                tenant.getDescription(),
                tenant.getAddress(),
                tenant.getTimeZone(),
                tenant.isActive(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }
}
