package com.example.managementmusicapp.service.impl;

import com.example.managementmusicapp.dto.UserRegistrationDto;
import com.example.managementmusicapp.entity.Role;
import com.example.managementmusicapp.entity.User;
import com.example.managementmusicapp.exception.ResourceNotFoundException;
import com.example.managementmusicapp.repository.RoleRepository;
import com.example.managementmusicapp.repository.UserRepository;
import com.example.managementmusicapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    private final RoleRepository roleRepository; // Cần để lấy ROLE_USER

    private final PasswordEncoder passwordEncoder; // Cần để mã hóa pass

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerNewUser(UserRegistrationDto dto) throws Exception {
        // 1. Kiểm tra mật khẩu khớp
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new Exception("Mật khẩu không khớp");
        }

        // 2. Kiểm tra username tồn tại
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new Exception("Tên đăng nhập đã tồn tại");
        }

        // 3. Tìm vai trò ROLE_USER (chúng ta đã tạo ở DataInitializer)
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new Exception("Không tìm thấy Role 'ROLE_USER'"));

        // 4. Tạo User mới
        User newUser = new User();
        newUser.setUsername(dto.getUsername());
        newUser.setEmail(dto.getEmail());
        newUser.setPassword(passwordEncoder.encode(dto.getPassword())); // Mã hóa
        newUser.setRoles(Set.of(userRole));
        newUser.setEnabled(true);

        return userRepository.save(newUser);
    }

    @Override
    public Page<User> findAll(String q, String sort, String dir, int page, int size) {
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortOrder = Sort.by(direction, sort);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);

        Specification<User> spec = (root, query, cb) -> {
            if (!StringUtils.hasText(q)) {
                return cb.conjunction();
            }
            String keyword = "%" + q.toLowerCase() + "%";
            // Tìm 'q' trong 'username' HOẶC 'email'
            return cb.or(
                    cb.like(cb.lower(root.get("username")), keyword),
                    cb.like(cb.lower(root.get("email")), keyword)
            );
        };

        return userRepository.findAll(spec, pageable);
    }

    @Override
    public long count() {
        return userRepository.count(); // Rất đơn giản!
    }

    @Override
    @Transactional // Đảm bảo hành động được lưu vào DB
    public void toggleUserStatus(Long userId) {
        // 1. Tìm user, nếu không thấy thì ném ra lỗi
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        // 2. Lật trạng thái: (true -> false) hoặc (false -> true)
        user.setEnabled(!user.isEnabled());

        // 3. Lưu lại vào database
        userRepository.save(user);
    }
}
