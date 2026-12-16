package com.bookwise.api.controller;

import com.bookwise.api.dto.BookableServiceRequestDto;
import com.bookwise.api.dto.BookableServiceResponseDto;
import com.bookwise.api.entity.BookableService;
import com.bookwise.api.service.BookableServiceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/services")
public class BookableServiceController {
    private BookableServiceService bookableServiceService;

    @Autowired
    public BookableServiceController(BookableServiceService bookableServiceService){
        this.bookableServiceService = bookableServiceService;
    }

    @PostMapping("/{tenantId}")
    public BookableServiceResponseDto save(@PathVariable Long tenantId, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BookableServiceRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(bookableServiceService.save(tenantId,userId,toEntity(dto)));
    }

    @GetMapping("/{tenantId}/{serviceId}")
    public BookableServiceResponseDto findById(@PathVariable Long tenantId,@PathVariable Long serviceId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(bookableServiceService.findById(tenantId,userId,serviceId));
    }

    @GetMapping("/{tenantId}")
    public List<BookableServiceResponseDto> findAll(@PathVariable Long tenantId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return bookableServiceService.findAll(tenantId,userId).stream().map(this::toDto).toList();
    }

    @GetMapping("/slug/{slug}")
    public List<BookableServiceResponseDto> findAllActiveByTenantSlug(@PathVariable String slug){
        return bookableServiceService.findAllActiveByTenantSlug(slug).stream().map(this::toDto).toList();
    }

    @PutMapping("/{tenantId}/{serviceId}")
    public BookableServiceResponseDto update(@PathVariable Long tenantId,@PathVariable Long serviceId,
                                             @AuthenticationPrincipal Jwt jwt,@Valid @RequestBody BookableServiceRequestDto dto){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(bookableServiceService.update(tenantId,userId,serviceId,toEntity(dto)));
    }
    @DeleteMapping("/{tenantId}/{serviceId}")
    public void delete(@PathVariable Long tenantId,@PathVariable Long serviceId,@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        bookableServiceService.delete(tenantId,userId,serviceId);
    }


    private BookableService toEntity(BookableServiceRequestDto dto){
        BookableService service = new BookableService();

        service.setName(dto.name());
        service.setDescription(dto.description());
        service.setDurationMinutes(dto.durationMinutes());
        service.setPrice(dto.price());

        return service;
    }
    private BookableServiceResponseDto toDto(BookableService service){
        return new BookableServiceResponseDto(
          service.getId(),
          service.getName(),
          service.getDescription(),
          service.getDurationMinutes(),
          service.getPrice(),
          service.isActive()
        );
    }
}
