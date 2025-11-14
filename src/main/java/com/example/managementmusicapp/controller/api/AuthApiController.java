package com.example.managementmusicapp.controller.api;

import com.example.managementmusicapp.config.JwtTokenProvider;
import com.example.managementmusicapp.dto.LoginRequest;
import com.example.managementmusicapp.dto.LoginResponse;
import com.example.managementmusicapp.dto.UserRegistrationDto;
import com.example.managementmusicapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth") // Tiền tố chung cho API xác thực
public class AuthApiController {

    @Autowired
    private AuthenticationManager authenticationManager; // Từ SecurityConfig

    @Autowired
    private UserService userService; // Tái sử dụng service đăng ký

    @Autowired
    private JwtTokenProvider tokenProvider; // Sẽ tạo ở bước 4

    /**
     * API Đăng nhập
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        // 1. Xác thực user (giống hệt Spring Security làm)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // 2. Nếu xác thực thành công, set vào SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Tạo JWT Token (Sẽ làm ở bước 4)
        String jwt = tokenProvider.generateToken(authentication);
        String username = authentication.getName();

        // Tạm thời trả về thông báo thành công (chưa có token)
        return ResponseEntity.ok(new LoginResponse(jwt, username));

    }

    /**
     * API Đăng ký
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationDto userDto) {
        try {
            userService.registerNewUser(userDto);
            return new ResponseEntity<>("Đăng ký người dùng thành công!", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
