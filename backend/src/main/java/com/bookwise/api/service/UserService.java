package com.bookwise.api.service;

import com.bookwise.api.entity.User;

public interface UserService {
    User save(String fullName,String email,String password);

    User findById(Long id);
}
