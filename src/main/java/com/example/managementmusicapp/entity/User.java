package com.example.managementmusicapp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, unique = true, nullable = false)
    private String username;

    @Column(length = 255, nullable = false)
    private String password; // Sẽ được mã hóa (BCrypt)

    @Column(length = 100, unique = true, nullable = false)
    private String email;

    private boolean enabled = true; // Dùng để khóa tài khoản nếu cần

    // Mối quan hệ Nhiều-Nhiều với Role
    @ManyToMany(fetch = FetchType.EAGER) // Load Role ngay khi load User
    @JoinTable(
            name = "users_roles", // Tên bảng trung gian
            joinColumns = @JoinColumn(name = "user_id"), // Khóa ngoại trỏ đến User
            inverseJoinColumns = @JoinColumn(name = "role_id") // Khóa ngoại trỏ đến Role
    )
    private Set<Role> roles = new HashSet<>();

}
