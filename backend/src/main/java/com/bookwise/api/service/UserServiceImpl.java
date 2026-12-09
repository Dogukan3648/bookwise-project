package com.bookwise.api.service;

import com.bookwise.api.entity.User;
import com.bookwise.api.exception.BookwiseException;
import com.bookwise.api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

@Service
public class UserServiceImpl implements UserService {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User save(String fullName, String email, String password) {
        if (fullName == null || fullName.isBlank() || fullName.trim().length() > 120) {
            throw new BookwiseException("Invalid full name", HttpStatus.BAD_REQUEST);
        }

        if (email == null || email.isBlank()) {
            throw new BookwiseException("Invalid email",HttpStatus.BAD_REQUEST);
        }
        if (password == null || password.isBlank() || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72){
            throw new BookwiseException("Invalid password",HttpStatus.BAD_REQUEST);
        }
        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 254) {
            throw new BookwiseException("Invalid email",HttpStatus.BAD_REQUEST);
        }
        if (userRepository.existsByEmail(email)){
            throw new BookwiseException("Email already exists",HttpStatus.CONFLICT);
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setActive(true);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        return userRepository.save(user);
    }

    @Override
    public User findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BookwiseException("User not found",HttpStatus.NOT_FOUND));

        if (!user.isActive()) {
            throw new BookwiseException("User is inactive",HttpStatus.FORBIDDEN);
        }
        return user;
    }
}
