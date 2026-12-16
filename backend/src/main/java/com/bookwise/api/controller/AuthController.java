package com.bookwise.api.controller;

import com.bookwise.api.dto.RegisterRequestDto;
import com.bookwise.api.dto.UserResponseDto;
import com.bookwise.api.entity.User;
import com.bookwise.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private UserService userService;

    @Autowired
    public AuthController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/register")

    public UserResponseDto register(@Valid @RequestBody RegisterRequestDto dto){
        User user = userService.save(dto.fullName(),dto.email(),dto.password());

        return toDto(user);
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
}
