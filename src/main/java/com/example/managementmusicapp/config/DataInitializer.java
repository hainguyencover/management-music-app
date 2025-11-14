package com.example.managementmusicapp.config;

import com.example.managementmusicapp.entity.Role;
import com.example.managementmusicapp.entity.User;
import com.example.managementmusicapp.repository.RoleRepository;
import com.example.managementmusicapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Tạo Roles (Chỉ tạo nếu chưa có)
        Role userRole = createRoleIfNotFound("ROLE_USER");
        Role adminRole = createRoleIfNotFound("ROLE_ADMIN");

        // 2. Tạo Admin User (Chỉ tạo nếu chưa có)
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            // Nhớ mã hóa mật khẩu!
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@music.com");
            admin.setEnabled(true);
            admin.setRoles(Set.of(adminRole, userRole)); // Admin có cả 2 quyền

            userRepository.save(admin);
            System.out.println(">>> Đã tạo user 'admin' với mật khẩu '123456'");
        }
    }

    private Role createRoleIfNotFound(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName))); // Giả sử Role có constructor nhận name
    }
}
