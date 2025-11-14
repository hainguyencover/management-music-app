package com.example.managementmusicapp.config;

import com.example.managementmusicapp.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ======== 1. MÁY MÃ HÓA MẬT KHẨU ========
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Sử dụng BCrypt để mã hóa, an toàn và tiêu chuẩn
        return new BCryptPasswordEncoder();
    }

    // ======== 2. CẤU HÌNH "BỘ NÃO" XÁC THỰC ========
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    // ======== 3. LUẬT LỆ (FILTER CHAIN) ========
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF (Cross-Site Request Forgery) cho các API
                // Admin (Thymeleaf) vẫn nên dùng CSRF, nhưng tạm tắt để đơn giản hóa
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                // --- PHÂN QUYỀN (AUTHORIZATION) ---
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Thêm dòng này
                        // Cho phép tất cả truy cập vào trang login, static (css, js)
                        .requestMatchers(
                                "/login",
                                "/register", // <-- THÊM VÀO ĐÂY
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/uploads/**", // Mở thư mục uploads
                                "/api/v1/auth/**" // Mở API login/register
                        ).permitAll()

                        // API: Yêu cầu vai trò USER
                        .requestMatchers("/api/v1/**").authenticated()

                        // ADMIN: Yêu cầu vai trò ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Tất cả các request khác đều cần đăng nhập
                        .anyRequest().authenticated()
                )

                // --- CẤU HÌNH CHO LUỒNG ADMIN (FORM LOGIN) ---
                .formLogin(form -> form
                        .loginPage("/login")        // Đường dẫn đến trang login (sẽ tạo ở bước 3)
                        .loginProcessingUrl("/perform_login") // URL mà form sẽ POST tới
                        .defaultSuccessUrl("/admin/dashboard", true) // Trang sau khi login thành công
                        .failureUrl("/login?error=true") // Trang khi login thất bại
                        .permitAll() // Cho phép tất cả truy cập trang login
                )

                // --- CẤU HÌNH CHO API (STATELESS) ---
//                .sessionManagement(session -> session
//                        // Bảo Spring KHÔNG tạo Session
//                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//                )

                // --- CẤU HÌNH LOGOUT ---
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        // 3. THÊM FILTER:
        // Bảo Spring: "Hãy chạy 'jwtAuthenticationFilter' TRƯỚC khi chạy filter
        // 'UsernamePasswordAuthenticationFilter' (filter login mặc định)"
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
