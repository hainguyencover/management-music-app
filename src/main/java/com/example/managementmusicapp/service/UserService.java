package com.example.managementmusicapp.service;

import com.example.managementmusicapp.dto.UserRegistrationDto;
import com.example.managementmusicapp.entity.User;
import org.springframework.data.domain.Page;


public interface UserService {
    User registerNewUser(UserRegistrationDto registrationDto) throws Exception;

    Page<User> findAll(String q, String sort, String dir, int page, int size);

    long count();

    void toggleUserStatus(Long userId);
}
