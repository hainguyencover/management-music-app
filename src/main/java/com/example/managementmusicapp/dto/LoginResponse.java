package com.example.managementmusicapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private String accessToken; // Chuỗi JWT
    private String tokenType = "Bearer";

    // Có thể thêm thông tin user nếu muốn
    private String username;

    // Constructor
    public LoginResponse(String accessToken, String username) {
        this.accessToken = accessToken;
        this.username = username;
    }
}
