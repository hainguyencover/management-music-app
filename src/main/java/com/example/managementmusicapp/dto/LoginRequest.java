package com.example.managementmusicapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

// Thêm @Data (hoặc @Getter/@Setter) của Lombok
@Data
@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "Tên đăng nhập không được trống")
    private String username;

    @NotBlank(message = "Mật khẩu không được trống")
    private String password;

}
