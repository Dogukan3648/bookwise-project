package com.bookwise.api.controller;

import com.bookwise.api.dto.TenantMembershipResponseDto;
import com.bookwise.api.dto.UserResponseDto;
import com.bookwise.api.entity.TenantMembership;
import com.bookwise.api.entity.User;
import com.bookwise.api.service.TenantMembershipService;
import com.bookwise.api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private UserService userService;
    private TenantMembershipService tenantMembershipService;

    @Autowired
    public UserController(UserService userService,TenantMembershipService tenantMembershipService){
        this.userService = userService;
        this.tenantMembershipService = tenantMembershipService;
    }


    @GetMapping("/me")
    public UserResponseDto findMe(@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return toDto(userService.findById(userId));
    }

    @GetMapping("/me/memberships")
    public List<TenantMembershipResponseDto> findAllByUserId(@AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());

        return tenantMembershipService.findAllByUserId(userId).stream().map(this::toMembershipDto).toList();
    }

    private UserResponseDto toDto(User user){
        return new UserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
    private TenantMembershipResponseDto toMembershipDto(TenantMembership membership){
        return new TenantMembershipResponseDto(
                membership.getId(),
                membership.getTenant().getId(),
                membership.getUser().getId(),
                membership.getRole(),
                membership.isActive(),
                membership.getCreatedAt(),
                membership.getUpdatedAt()
        );
    }


}
